#!/bin/bash

# Initialize blockchain security system
echo "Initializing blockchain security system..."

# Start application
java -jar target/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --blockchain.api.key=${BLOCKCHAIN_API_KEY} \
    --network.url=${NETWORK_URL}

# Handle errors
if [ $? -ne 0 ]; then
    echo "Failed to start blockchain security system"
    exit 1
fi

# Wait for service to start
sleep 5

# Verify service status
curl -s http://localhost:8085/actuator/health
if [ $? -ne 0 ]; then
    echo "Service health check failed"
    exit 1
fi

echo "Blockchain security system started successfully"
