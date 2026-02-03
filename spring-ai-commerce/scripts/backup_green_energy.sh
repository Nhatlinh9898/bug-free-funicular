#!/bin/bash

# Backup green energy system
# Script này sẽ:
# 1. Sao lưu dữ liệu
# 2. Ghi log
# 3. Xóa dữ liệu cũ
# 4. Kiểm tra và xác nhận

# Set backup variables
SERVICE_NAME="green-energy-ai-service"
BACKUP_DIR="/var/backups/green-energy"
MAX_BACKUPS=7

# Kiểm tra và cài đặt dependencies
echo "kiem tra dependencies..."
docker --version || { echo "Docker không được cài đặt"; exit 1; }
date --version || { echo "date không được cài đặt"; exit 1; }

# Tạo thư mục sao lưu
echo "tạo thư mục sao lưu..."
mkdir -p $BACKUP_DIR

# Tạo tên file sao lưu
BACKUP_FILE="$BACKUP_DIR/green_energy_backup_$(date +%Y%m%d_%H%M%S).tar.gz"

echo "đang tạo sao lưu..."
docker exec $SERVICE_NAME \
    tar czf - /app/data /app/logs /app/config /app/sensor-data /app/energy-metrics \
    | gzip > $BACKUP_FILE

# Kiểm tra sao lưu
echo "kiem tra sao lưu..."
if [ $? -ne 0 ]; then
    echo "Lỗi: Không thể tạo sao lưu"
    exit 1
fi

# Xóa sao lưu cũ
echo "xóa sao lưu cũ..."
find $BACKUP_DIR -type f -name "green_energy_backup_*.tar.gz" -mtime +$MAX_BACKUPS -exec rm {} \;

# Ghi log sao lưu
echo "ghi log sao lưu..."
LOG_FILE="$BACKUP_DIR/backup.log"
echo "$(date): Sao lưu thành công: $BACKUP_FILE" >> $LOG_FILE

# Kiểm tra và xác nhận
echo "kiem tra và xác nhận..."
if [ -f "$BACKUP_FILE" ]; then
    echo "Sao lưu thành công!"
    echo "File sao lưu: $BACKUP_FILE"
    echo "Kích thước: $(du -h $BACKUP_FILE | cut -f1)"
else
    echo "Lỗi: File sao lưu không tồn tại"
    exit 1
fi
