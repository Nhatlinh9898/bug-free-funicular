FROM openjdk:17-slim

# Set working directory
WORKDIR /app

# Copy Maven wrapper
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

# Install dependencies
RUN ./mvnw dependency:go-offline

# Build the application
RUN ./mvnw package -DskipTests

# Copy application files
COPY target/spring-ai-system.jar app.jar
COPY src/main/resources/scripts/ /app/scripts/
COPY src/main/resources/models/ /app/models/

# Install dependencies for Gemma
RUN apt-get update && apt-get install -y \
    curl \
    wget \
    git \
    && rm -rf /var/lib/apt/lists/*

# Set environment variables
ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENV SPRING_PROFILES_ACTIVE=prod

# Expose ports
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# Start script
COPY docker-entrypoint.sh /app/
RUN chmod +x /app/docker-entrypoint.sh

# Start the application
ENTRYPOINT ["/app/docker-entrypoint.sh"]
