FROM openjdk:17-slim

# Set working directory
WORKDIR /app

# Copy application files
COPY target/spring-ai-commerce.jar .
COPY config/ config/

# Copy models
COPY models/ models/

# Copy blockchain configuration
COPY blockchain/ blockchain/

# Expose application port
EXPOSE 8080

# Entry point
ENTRYPOINT ["java", "-jar", "spring-ai-commerce.jar"]
