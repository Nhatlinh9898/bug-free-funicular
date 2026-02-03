#!/bin/bash

# Monitor blockchain security system
# Script này sẽ:
# 1. Kiểm tra trạng thái dịch vụ
# 2. Theo dõi hiệu suất
# 3. Báo cáo lỗi
# 4. Ghi log

# Set monitoring variables
SERVICE_NAME="blockchain-security-ai-service"
PORT=8085
LOG_FILE="/var/log/blockchain-monitor.log"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
curl --version || { echo "curl không được cài đặt"; exit 1; }

# Kiểm tra trạng thái container
echo "kiem tra trạng thái container..."
docker ps | grep $SERVICE_NAME
docker logs $SERVICE_NAME --tail 50

# Kiểm tra sức khỏe dịch vụ
echo "kiem tra sức khỏe dịch vụ..."
health=$(curl -s http://localhost:$PORT/actuator/health)
echo "Health status: $health"

# Theo dõi hiệu suất
echo "theo dõi hiệu suất..."
metrics=$(curl -s http://localhost:$PORT/actuator/metrics)
echo "Performance metrics: $metrics"

# Kiểm tra lỗi
echo "kiem tra lỗi..."
errors=$(docker logs $SERVICE_NAME 2>&1 | grep -i "error\|exception")
if [ -n "$errors" ]; then
    echo "Lỗi được phát hiện:"
    echo "$errors"
fi

# Ghi log
if [ -f "$LOG_FILE" ]; then
    echo "$(date): Trạng thái dịch vụ: $health" >> $LOG_FILE
    echo "$(date): Hiệu suất: $metrics" >> $LOG_FILE
    echo "$(date): Lỗi: $errors" >> $LOG_FILE
else
    echo "Không thể ghi log: File $LOG_FILE không tồn tại"
fi

# Kiểm tra và cảnh báo
if [[ $health != *"UP"* ]]; then
    echo "CẢNH BÁO: Dịch vụ không hoạt động!"
    echo "Trạng thái: $health"
    echo "Xem log: $LOG_FILE"
fi
