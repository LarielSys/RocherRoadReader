# Stage 1: Build the application
FROM gradle:8.4.0-jdk21-alpine AS build
WORKDIR /app
COPY src/main/resources/oci_api_key.pem /app/resources/
COPY --chown=gradle:gradle . .
RUN gradle build --no-daemon -x test

# Stage 2: Run the application
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]