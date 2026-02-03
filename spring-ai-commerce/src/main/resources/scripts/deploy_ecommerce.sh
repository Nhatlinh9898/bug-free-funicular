#!/bin/bash

# Build the project
mvn clean package -DskipTests

# Build Docker image
docker build -t ecommerce-ai:latest .

# Run Docker container
docker run -d \
    --name ecommerce-ai \
    -p 8080:8080 \
    -v /path/to/models:/app/models \
    -v /path/to/blockchain:/app/blockchain \
    -e DB_HOST=${DB_HOST:-localhost} \
    -e DB_PORT=${DB_PORT:-3306} \
    -e DB_NAME=${DB_NAME:-ecommerce_db} \
    -e DB_USER=${DB_USER:-root} \
    -e DB_PASSWORD=${DB_PASSWORD:-root} \
    -e JWT_SECRET=${JWT_SECRET:-your-secret-key-here} \
    ecommerce-ai:latest
