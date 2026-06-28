FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY target/medicine-service-1.0.0.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
