package com.medicare.gateway.filter;

import com.medicare.gateway.config.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Predicate;

@Component
public class AuthenticationFilter implements GlobalFilter {

    @Autowired
    private JwtUtils jwtUtils;

    // Open endpoints that do not require authentication
    private final List<String> openApiEndpoints = List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/v3/api-docs",
            "/swagger-ui"
    );

    private final Predicate<ServerHttpRequest> isSecured = request -> {
        String path = request.getURI().getPath();
        
        // Allow GET requests to medicine catalog without authentication
        if (path.startsWith("/api/v1/medicines") && request.getMethod().name().equalsIgnoreCase("GET")) {
            return false;
        }

        return openApiEndpoints.stream().noneMatch(path::contains);
    };

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (isSecured.test(request)) {
            if (this.isAuthMissing(request)) {
                return this.onError(exchange, "Authorization header is missing", HttpStatus.UNAUTHORIZED);
            }

            final String token = this.getAuthHeader(request);

            if (jwtUtils.isInvalid(token)) {
                return this.onError(exchange, "Authorization token is invalid", HttpStatus.UNAUTHORIZED);
            }

            Claims claims = jwtUtils.getClaims(token);
            this.populateRequestWithHeaders(exchange, claims);
        }
        return chain.filter(exchange);
    }

    private boolean isAuthMissing(ServerHttpRequest request) {
        return !request.getHeaders().containsKey("Authorization");
    }

    private String getAuthHeader(ServerHttpRequest request) {
        String header = request.getHeaders().getOrEmpty("Authorization").get(0);
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);
        return response.setComplete();
    }

    private void populateRequestWithHeaders(ServerWebExchange exchange, Claims claims) {
        String userId = String.valueOf(claims.get("id"));
        String email = claims.getSubject();
        String role = String.valueOf(claims.get("role"));

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Id", userId)
                .header("X-User-Email", email)
                .header("X-User-Role", role)
                .build();
        exchange.mutate().request(mutatedRequest).build();
    }
}
