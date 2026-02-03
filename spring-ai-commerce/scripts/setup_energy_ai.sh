#!/bin/bash

# Cấu hình AI tiêu thụ năng lượng
# Script này sẽ:
# 1. Triển khai hệ thống giám sát năng lượng
# 2. Cấu hình các cảm biến và phân tích mùa
# 3. Thiết lập hệ thống tối ưu hóa năng lượng
# 4. Kiểm tra trạng thái hệ thống sau khi triển khai

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:energy"
SERVICE_NAME="energy-ai-service"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với năng lượng
echo "xây dựng Docker image năng lượng..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.energy .

# Dừng và xóa container cũ
echo "dừng và xóa container năng lượng cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container năng lượng
echo "triển khai container năng lượng..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8082:8082 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=energy \
    -e ENERGY_API_KEY="${ENERGY_API_KEY:-demo_key}" \
    -e SENSOR_URL="${SENSOR_URL:-http://localhost:8083}" \
    $DOCKER_IMAGE

# Chờ dịch vụ khởi động
echo "đợi dịch vụ khởi động..."
sleep 5

# Khởi tạo các thành phần giám sát năng lượng
echo "khởi tạo thành phần giám sát năng lượng..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=energy \
    --init.energy-monitoring=true \
    --init.seasonal-analysis=true \
    --init.optimization=true

# Cấu hình hệ thống
echo "cấu hình hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=energy \
    --config.sensors=true \
    --config.thresholds=true \
    --config.optimization-rules=true

# Kiểm tra trạng thái hệ thống
echo "kiểm tra trạng thái hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=energy \
    --check.energy.status \
    --check.sensor.status \
    --check.optimization.status

# Kiểm tra và xác nhận triển khai
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Energy monitoring system initialized"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Hệ thống đang chạy tại: http://localhost:8082"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "Energy endpoints:"
echo "- Energy Monitoring: http://localhost:8082/api/energy/monitoring"
echo "- Seasonal Analysis: http://localhost:8082/api/energy/seasonal"
echo "- Optimization: http://localhost:8082/api/energy/optimization"
echo "- Sensor Status: http://localhost:8082/api/energy/sensors"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công hệ thống năng lượng AI" >> $PROJECT_DIR/deployment.log
