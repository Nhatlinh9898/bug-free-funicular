#!/bin/bash

# Cấu hình AI theo dõi tiền điện tử
# Script này sẽ:
# 1. Triển khai hệ thống theo dõi thị trường
# 2. Cấu hình phân tích xu hướng
# 3. Thiết lập hệ thống cảnh báo
# 4. Kiểm tra trạng thái hệ thống

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:crypto"
SERVICE_NAME="crypto-market-ai-service"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với AI tiền điện tử
echo "xây dựng Docker image tiền điện tử..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.crypto .

# Dừng và xóa container cũ
echo "dừng và xóa container tiền điện tử cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container tiền điện tử
echo "triển khai container tiền điện tử..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8084:8084 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=crypto \
    -e CRYPTO_API_KEY="${CRYPTO_API_KEY:-demo_key}" \
    -e EXCHANGE_URL="${EXCHANGE_URL:-http://localhost:8085}" \
    $DOCKER_IMAGE

# Chờ dịch vụ khởi động
echo "đợi dịch vụ khởi động..."
sleep 5

# Khởi tạo các thành phần thị trường
echo "khởi tạo thành phần thị trường..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=crypto \
    --init.market-monitoring=true \
    --init.trend-analysis=true \
    --init.trading=true

# Cấu hình hệ thống
echo "cấu hình hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=crypto \
    --config.exchange=true \
    --config.alert-rules=true \
    --config.trading-rules=true

# Kiểm tra trạng thái hệ thống
echo "kiểm tra trạng thái hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=crypto \
    --check.market.status \
    --check.trend.status \
    --check.trading.status

# Kiểm tra và xác nhận triển khai
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Crypto market monitoring system initialized"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Hệ thống đang chạy tại: http://localhost:8084"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "Crypto Market endpoints:"
echo "- Market Monitoring: http://localhost:8084/api/crypto/market"
echo "- Trend Analysis: http://localhost:8084/api/crypto/trend"
echo "- Trading: http://localhost:8084/api/crypto/trading"
echo "- Analytics: http://localhost:8084/api/crypto/analytics"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công hệ thống tiền điện tử AI" >> $PROJECT_DIR/deployment.log
