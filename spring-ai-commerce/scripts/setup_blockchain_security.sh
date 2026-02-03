#!/bin/bash

# Cấu hình AI bảo mật blockchain
# Script này sẽ:
# 1. Triển khai hệ thống bảo mật blockchain
# 2. Cấu hình phát hiện gian lận
# 3. Thiết lập kiểm tra hợp đồng
# 4. Kiểm tra trạng thái hệ thống

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:blockchain"
SERVICE_NAME="blockchain-security-ai-service"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với AI bảo mật blockchain
echo "xây dựng Docker image bảo mật blockchain..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.blockchain .

# Dừng và xóa container cũ
echo "dừng và xóa container bảo mật blockchain cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container bảo mật blockchain
echo "triển khai container bảo mật blockchain..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8085:8085 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=blockchain \
    -e BLOCKCHAIN_API_KEY="${BLOCKCHAIN_API_KEY:-demo_key}" \
    -e NETWORK_URL="${NETWORK_URL:-http://localhost:8086}" \
    $DOCKER_IMAGE

# Chờ dịch vụ khởi động
echo "đợi dịch vụ khởi động..."
sleep 5

# Khởi tạo các thành phần bảo mật
echo "khởi tạo thành phần bảo mật..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --init.security-monitoring=true \
    --init.fraud-detection=true \
    --init.smart-contract=true

# Cấu hình hệ thống
echo "cấu hình hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --config.security-rules=true \
    --config.fraud-rules=true \
    --config.contract-rules=true

# Kiểm tra trạng thái hệ thống
echo "kiểm tra trạng thái hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --check.security.status \
    --check.fraud.status \
    --check.contract.status

# Kiểm tra và xác nhận triển khai
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Blockchain security system initialized"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Hệ thống đang chạy tại: http://localhost:8085"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "Blockchain Security endpoints:"
echo "- Security Monitoring: http://localhost:8085/api/blockchain/security"
echo "- Fraud Detection: http://localhost:8085/api/blockchain/fraud"
echo "- Smart Contract: http://localhost:8085/api/blockchain/contract"
echo "- Analytics: http://localhost:8085/api/blockchain/analytics"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công hệ thống bảo mật blockchain AI" >> $PROJECT_DIR/deployment.log
