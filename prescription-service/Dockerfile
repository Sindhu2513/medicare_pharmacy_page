FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY target/prescription-service-1.0.0.jar app.jar
EXPOSE 8087
ENTRYPOINT ["java", "-jar", "app.jar"]
