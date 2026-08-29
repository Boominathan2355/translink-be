# Multi-stage Dockerfile for translink-be Spring Boot application

# Stage 1: Build stage
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy pom.xml and Maven wrapper files
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw mvnw.cmd ./

# Copy source code
COPY src ./src

# Make mvnw executable and build the application
RUN chmod +x ./mvnw && ./mvnw clean package -DskipTests -q

# Stage 2: Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install wget for health checks
RUN apk add --no-cache wget

# Copy the built JAR from builder stage
COPY --from=builder /app/target/translink-be-0.1.0.jar app.jar

# Expose port 4000 (configured in application.yml)
EXPOSE 4000

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:4000/api/v1/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
CMD ["--spring.profiles.active=default"]
