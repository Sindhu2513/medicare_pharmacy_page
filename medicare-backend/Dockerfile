FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY target/medicare-backend-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
