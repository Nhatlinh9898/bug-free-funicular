#!/bin/bash

# Cấu hình AI dòng tiền doanh nghiệp
# Script này sẽ:
# 1. Triển khai hệ thống quản lý dòng tiền
# 2. Cấu hình dự đoán dòng tiền
# 3. Thiết lập hệ thống cảnh báo
# 4. Kiểm tra trạng thái hệ thống

# Set deployment variables
PROJECT_DIR="$HOME/spring-ai-commerce"
DOCKER_IMAGE="spring-ai-commerce:cashflow"
SERVICE_NAME="cashflow-ai-service"

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
java --version || { echo "Java không được cài đặt"; exit 1; }

# Xây dựng Docker image với AI dòng tiền
echo "xây dựng Docker image dòng tiền..."
docker build -t $DOCKER_IMAGE -f $PROJECT_DIR/Dockerfile.cashflow .

# Dừng và xóa container cũ
echo "dừng và xóa container dòng tiền cũ..."
docker stop $SERVICE_NAME || true
docker rm $SERVICE_NAME || true

# Triển khai container dòng tiền
echo "triển khai container dòng tiền..."
docker run -d \
    --name $SERVICE_NAME \
    -p 8083:8083 \
    -v $PROJECT_DIR:/app \
    -e SPRING_PROFILES_ACTIVE=cashflow \
    -e CASHFLOW_API_KEY="${CASHFLOW_API_KEY:-demo_key}" \
    -e MONITORING_URL="${MONITORING_URL:-http://localhost:8084}" \
    $DOCKER_IMAGE

# Chờ dịch vụ khởi động
echo "đợi dịch vụ khởi động..."
sleep 5

# Khởi tạo các thành phần dòng tiền
echo "khởi tạo thành phần dòng tiền..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=cashflow \
    --init.cashflow-monitoring=true \
    --init.prediction=true \
    --init.alerts=true

# Cấu hình hệ thống
echo "cấu hình hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=cashflow \
    --config.thresholds=true \
    --config.alert-rules=true \
    --config.prediction-rules=true

# Kiểm tra trạng thái hệ thống
echo "kiểm tra trạng thái hệ thống..."
docker exec $SERVICE_NAME \
    java -jar /app/spring-ai-commerce.jar \
    --spring.profiles.active=cashflow \
    --check.cashflow.status \
    --check.prediction.status \
    --check.alerts.status

# Kiểm tra và xác nhận triển khai
echo "kiểm tra và xác nhận triển khai..."
docker logs $SERVICE_NAME --tail 50 | grep "Cash flow monitoring system initialized"
if [ $? -eq 0 ]; then
    echo "Triển khai thành công!"
    echo "Hệ thống đang chạy tại: http://localhost:8083"
else
    echo "Triển khai thất bại! Kiểm tra logs:"
    docker logs $SERVICE_NAME
    exit 1
fi

# Hiển thị thông tin hữu ích
echo "======================="
echo "Cash Flow endpoints:"
echo "- Real-time Monitoring: http://localhost:8083/api/cashflow/monitoring"
echo "- Prediction: http://localhost:8083/api/cashflow/prediction"
echo "- Alerts: http://localhost:8083/api/cashflow/alerts"
echo "- Analytics: http://localhost:8083/api/cashflow/analytics"
echo "======================="

# Lưu trạng thái triển khai
echo "$(date): Triển khai thành công hệ thống dòng tiền AI" >> $PROJECT_DIR/deployment.log
