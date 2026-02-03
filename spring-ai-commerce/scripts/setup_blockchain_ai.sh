#!/bin/bash

# Cài đặt hệ thống blockchain
# Script này sẽ:
# 1. Triển khai hệ thống blockchain
# 2. Khởi tạo và cấu hình smart contracts
# 3. Kiểm tra trạng thái blockchain
# 4. Thiết lập hệ thống thanh toán phi tập trung

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:blockchain"
SERVICE_NAME="blockchain-ai-service"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với blockchain
echo "xây dựng Docker image blockchain..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.blockchain .

# Dừng và xóa container cũ
echo "dừng và xóa container blockchain cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container blockchain
echo "triển khai container blockchain..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8081:8081 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=blockchain \
    -e BLOCKCHAIN_NETWORK="${BLOCKCHAIN_NETWORK:-ethereum}" \
    -e NETWORK_URL="${NETWORK_URL:-http://localhost:8545}" \
    $DOCKER_IMAGE

# Chờ blockchain khởi động
echo "đợi blockchain khởi động..."
sleep 10

# Khởi tạo blockchain network
echo "khởi tạo blockchain network..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --init.blockchain=true \
    --init.smart-contracts=true \
    --init.payment-gateway=true

# Cấu hình smart contracts
echo "cấu hình smart contracts..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --config.contracts=true \
    --config.gas-limits=true \
    --config.transaction-fees=true

# Kiểm tra trạng thái blockchain
echo "kiểm tra trạng thái blockchain..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --check.blockchain.status \
    --check.smart-contracts

# Kiểm tra và xác nhận triển khai
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Blockchain network initialized"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Blockchain network: $BLOCKCHAIN_NETWORK"
    echo "Network URL: $NETWORK_URL"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "Blockchain endpoints:"
echo "- Smart Contracts: http://localhost:8081/api/blockchain/contracts"
echo "- Payment Gateway: http://localhost:8081/api/blockchain/payment"
echo "- Network Status: http://localhost:8081/api/blockchain/status"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công hệ thống blockchain" >> $PROJECT_DIR/deployment.log
