#!/bin/bash

# Cài đặt AI tài chính doanh nghiệp
# Script này sẽ:
# 1. Xây dựng Docker image cho dịch vụ tài chính AI
# 2. Triển khai container với cấu hình tài chính
# 3. Khởi tạo các thành phần AI tài chính
# 4. Kiểm tra trạng thái dịch vụ sau khi triển khai

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:finance"
SERVICE_NAME="finance-ai-service"

# Kiểm tra và cài đặt các dependencies cần thiết
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với các dependencies tài chính
echo "xây dựng Docker image..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.finance .

# Dừng và xóa container cũ nếu tồn tại
echo "dừng và xóa container cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container mới với cấu hình tài chính
echo "triển khai container mới..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8080:8080 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=finance \
    -e FINANCE_API_KEY="${FINANCE_API_KEY:-demo_key}" \
    -e DATABASE_URL="${DATABASE_URL:-jdbc:mysql://localhost:3306/finance_db}" \
    $DOCKER_IMAGE

# Chờ dịch vụ khởi động
echo "đợi dịch vụ khởi động..."
sleep 5

# Kiểm tra trạng thái container
echo "kiểm tra trạng thái container..."
docker ps | grep $SERVICE_NAME

# Khởi tạo các thành phần AI tài chính
echo "khởi tạo thành phần AI tài chính..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=finance \
    --init.business=true \
    --init.cost=true \
    --init.financial=true \
    --init.risk-analysis=true \
    --init.forecasting=true

# Cấu hình các thông số tài chính
echo "cấu hình thông số tài chính..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=finance \
    --config.thresholds=true \
    --config.alerts=true \
    --config.notifications=true

# Kiểm tra và xác nhận triển khai thành công
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Started SpringAiCommerceApplication"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Dịch vụ đang chạy tại: http://localhost:8080"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "API endpoints:"
echo "- Business Management: http://localhost:8080/api/business"
echo "- Cost Optimization: http://localhost:8080/api/cost"
echo "- Financial Tracking: http://localhost:8080/api/financial"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công dịch vụ tài chính AI" >> $PROJECT_DIR/deployment.log
