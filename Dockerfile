# Use OpenJDK 24 for building the application
FROM openjdk:24-jdk-slim as builder

# Set working directory
WORKDIR /app

# Copy Gradle wrapper and configuration files
COPY gradlew ./
COPY gradle gradle
COPY build.gradle ./
COPY settings.gradle ./

# Download dependencies (this layer will be cached if dependencies don't change)
RUN ./gradlew dependencies --no-daemon

# Copy source code
COPY src ./src

# Build the application
RUN ./gradlew bootJar --no-daemon

# Production stage
FROM openjdk:24-jre-slim

# Create non-root user for security
RUN addgroup --system spring && adduser --system spring --ingroup spring

# Set working directory
WORKDIR /app

# Copy the built JAR from builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Change ownership to spring user
RUN chown spring:spring app.jar

# Switch to non-root user
USER spring:spring

# Expose port (adjust if your app uses a different port)
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
