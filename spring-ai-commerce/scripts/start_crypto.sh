#!/bin/bash

# Initialize crypto market system
echo "Initializing crypto market system..."

# Start application
java -jar target/spring-ai-commerce.jar \
    --spring.profiles.active=crypto \
    --crypto.api.key=${CRYPTO_API_KEY} \
    --exchange.url=${EXCHANGE_URL}

# Handle errors
if [ $? -ne 0 ]; then
    echo "Failed to start crypto market system"
    exit 1
fi

# Wait for service to start
sleep 5

# Verify service status
curl -s http://localhost:8084/actuator/health
if [ $? -ne 0 ]; then
    echo "Service health check failed"
    exit 1
fi

echo "Crypto market system started successfully"
