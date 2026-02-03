#!/bin/bash

# Build the project
mvn clean install

# Build Docker image
docker build -t spring-ai-commerce .

# Run Docker container
docker run -d --name spring-ai-commerce -p 8080:8080 spring-ai-commerce

# Wait for service to start
sleep 5

# Check service status
curl -X GET http://localhost:8080/api/health

# Initialize AI models
java -cp target/spring-ai-commerce.jar com.ecommerce.ai.InitAIModels

# Start AI services
java -cp target/spring-ai-commerce.jar com.ecommerce.ai.StartAIServices

echo "AI Commerce Service deployed successfully!"
