package com.medicare.order.client;

import com.medicare.order.dto.CartDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service")
public interface CartClient {

    @GetMapping("/api/v1/cart")
    ResponseEntity<CartDto> getCart(@RequestHeader("X-User-Id") Long customerId);

    @DeleteMapping("/api/v1/cart/clear")
    ResponseEntity<Void> clearCart(@RequestHeader("X-User-Id") Long customerId);
}
