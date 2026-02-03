#!/bin/bash

# Maintain blockchain security system
# Script này sẽ:
# 1. Kiểm tra và tối ưu hóa
# 2. Xóa dữ liệu cũ
# 3. Cập nhật cấu hình
# 4. Kiểm tra và xác nhận

# Set maintenance variables
SERVICE_NAME="blockchain-security-ai-service"
MAINTENANCE_DIR="/var/maintenance/blockchain"
LOG_FILE="$MAINTENANCE_DIR/maintenance.log"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
date --version || { echo "date không được cài đặt"; exit 1; }

# Tạo thư mục bảo trì
echo "tạo thư mục bảo trì..."
mkdir -p $MAINTENANCE_DIR

# Kiểm tra và tối ưu hóa
echo "kiểm tra và tối ưu hóa..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --maintenance.check=true \
    --maintenance.optimize=true

# Xóa dữ liệu cũ
echo "xóa dữ liệu cũ..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --maintenance.cleanup=true \
    --cleanup.days=30

# Cập nhật cấu hình
echo "cập nhật cấu hình..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --maintenance.update-config=true

# Kiểm tra hiệu suất
echo "kiểm tra hiệu suất..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=blockchain \
    --maintenance.check-performance=true

# Ghi log bảo trì
echo "ghi log bảo trì..."
echo "$(date): Bảo trì hệ thống bảo mật blockchain" >> $LOG_FILE
echo "- Kiểm tra: Hoàn thành" >> $LOG_FILE
echo "- Tối ưu hóa: Hoàn thành" >> $LOG_FILE
echo "- Xóa dữ liệu cũ: Hoàn thành" >> $LOG_FILE
echo "- Cập nhật cấu hình: Hoàn thành" >> $LOG_FILE

# Kiểm tra và xác nhận
echo "kiem tra và xác nhận..."
health=$(curl -s http://localhost:8085/actuator/health)
if [[ $health == *"UP"* ]]; then
    echo "Bảo trì thành công!"
    echo "Trạng thái hệ thống: UP"
else
    echo "Lỗi: Hệ thống không hoạt động sau bảo trì"
    echo "Trạng thái: $health"
    exit 1
fi
