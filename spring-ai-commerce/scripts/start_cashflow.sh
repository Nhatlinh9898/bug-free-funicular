#!/bin/bash

# Initialize cash flow system
echo "Initializing cash flow system..."

# Start application
java -jar target/spring-ai-commerce.jar \
    --spring.profiles.active=cashflow \
    --cashflow.api.key=${CASHFLOW_API_KEY} \
    --monitoring.url=${MONITORING_URL}

# Handle errors
if [ $? -ne 0 ]; then
    echo "Failed to start cash flow system"
    exit 1
fi

# Wait for service to start
sleep 5

# Verify service status
curl -s http://localhost:8083/actuator/health
if [ $? -ne 0 ]; then
    echo "Service health check failed"
    exit 1
fi

echo "Cash flow system started successfully"
