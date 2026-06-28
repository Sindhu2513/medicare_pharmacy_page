FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY target/cart-service-1.0.0.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
