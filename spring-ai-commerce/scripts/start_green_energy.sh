#!/bin/bash

# Initialize green energy system
echo "Initializing green energy system..."

# Start application
java -jar target/spring-ai-commerce.jar \
    --spring.profiles.active=green-energy \
    --energy.api.key=${ENERGY_API_KEY} \
    --sensor.url=${SENSOR_URL}

# Handle errors
if [ $? -ne 0 ]; then
    echo "Failed to start green energy system"
    exit 1
fi

# Wait for service to start
sleep 5

# Verify service status
curl -s http://localhost:8086/actuator/health
if [ $? -ne 0 ]; then
    echo "Service health check failed"
    exit 1
fi

echo "Green energy system started successfully"
