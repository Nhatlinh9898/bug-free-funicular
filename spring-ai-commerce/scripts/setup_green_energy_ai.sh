#!/bin/bash

# Cấu hình AI năng lượng xanh
# Script này sẽ:
# 1. Triển khai hệ thống theo dõi năng lượng xanh
# 2. Cấu hình tối ưu hóa năng lượng
# 3. Thiết lập giảm lượng khí thải
# 4. Kiểm tra trạng thái hệ thống

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:green-energy"
SERVICE_NAME="green-energy-ai-service"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với AI năng lượng xanh
echo "xây dựng Docker image năng lượng xanh..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.green-energy .

# Dừng và xóa container cũ
echo "dừng và xóa container năng lượng xanh cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container năng lượng xanh
echo "triển khai container năng lượng xanh..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8086:8086 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=green-energy \
    -e ENERGY_API_KEY="${ENERGY_API_KEY:-demo_key}" \
    -e SENSOR_URL="${SENSOR_URL:-http://localhost:8087}" \
    $DOCKER_IMAGE

# Chờ dịch vụ khởi động
echo "đợi dịch vụ khởi động..."
sleep 5

# Khởi tạo các thành phần năng lượng xanh
echo "khởi tạo thành phần năng lượng xanh..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=green-energy \
    --init.energy-monitoring=true \
    --init.optimization=true \
    --init.carbon-tracking=true

# Cấu hình hệ thống
echo "cấu hình hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=green-energy \
    --config.energy-rules=true \
    --config.optimization-rules=true \
    --config.carbon-rules=true

# Kiểm tra trạng thái hệ thống
echo "kiểm tra trạng thái hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=green-energy \
    --check.energy.status \
    --check.optimization.status \
    --check.carbon.status

# Kiểm tra và xác nhận triển khai
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Green energy system initialized"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Hệ thống đang chạy tại: http://localhost:8086"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "Green Energy endpoints:"
echo "- Energy Monitoring: http://localhost:8086/api/energy/monitoring"
echo "- Optimization: http://localhost:8086/api/energy/optimization"
echo "- Carbon Tracking: http://localhost:8086/api/energy/carbon"
echo "- Analytics: http://localhost:8086/api/energy/analytics"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công hệ thống năng lượng xanh AI" >> $PROJECT_DIR/deployment.log
