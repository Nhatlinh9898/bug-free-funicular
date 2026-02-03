#!/bin/bash

# Build the application
echo "Building Spring AI Commerce..."
mvn clean package -DskipTests

# Build Docker image
echo "Building Docker image..."
docker build -t spring-ai-commerce .

# Start services using docker-compose
echo "Starting services with docker-compose..."
docker-compose up -d

# Wait for services to start
echo "Waiting for services to start..."
sleep 30

# Verify services are running
echo "Verifying services..."
docker-compose ps

# Show logs
echo "Showing logs..."
docker-compose logs -f spring-ai-commerce
