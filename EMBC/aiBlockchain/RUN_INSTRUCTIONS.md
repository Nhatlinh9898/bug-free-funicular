# Hướng dẫn chạy ứng dụng AI Blockchain

## Yêu cầu hệ thống
- Java JDK 11 hoặc cao hơn
- Maven 3.6.3 hoặc cao hơn
- Node.js và npm (cho phần frontend và smart contract)
- MySQL (cho môi trường production)
- Ganache (cho môi trường phát triển local)

## Các lệnh chạy

### 1. Chạy môi trường phát triển (development)
```bash
# Mặc định sử dụng H2 in-memory database và Ganache
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 2. Chạy môi trường kiểm thử (test)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

### 3. Chạy môi trường sản xuất (production)
Có 2 cách để chạy môi trường production:

#### Cách 1: Sử dụng file batch (dễ dàng)
```bash
# Chỉ cần chạy file batch
run-prod.bat
```

#### Cách 2: Chạy thủ công
```bash
# Trên Windows
set SPRING_PROFILES_ACTIVE=prod
set CONTRACT_ADDRESS=0x123...
set CONTRACT_OWNER_ADDRESS=0x456...
mvn spring-boot:run

# Trên Linux/macOS
export SPRING_PROFILES_ACTIVE=prod
export CONTRACT_ADDRESS=0x123...
export CONTRACT_OWNER_ADDRESS=0x456...
mvn spring-boot:run
```

## Cấu hình biến môi trường
Các biến môi trường có thể được đặt trong file `.env` hoặc export trực tiếp trong terminal.

### Các biến môi trường quan trọng:
- `SPRING_PROFILES_ACTIVE`: Xác định môi trường chạy (dev, test, prod)
- `CONTRACT_ADDRESS`: Địa chỉ của smart contract đã triển khai
- `CONTRACT_OWNER_ADDRESS`: Địa chỉ ví của chủ sở hữu hợp đồng
- `PRIVATE_KEY`: Khóa riêng tư để ký giao dịch (chỉ dùng cho môi trường phát triển)
- `INFURA_PROJECT_ID`: ID dự án Infura (nếu dùng mạng testnet/mainnet)

## Truy cập ứng dụng
- Ứng dụng sẽ chạy tại: http://localhost:8081
- H2 Console (chỉ trong môi trường dev): http://localhost:8081/h2-console
  - JDBC URL: jdbc:h2:mem:devdb
  - User Name: sa
  - Password: (để trống)

## Ghi chú
- Luôn đảm bảo cơ sở dữ liệu đang chạy trước khi khởi động ứng dụng
- Đối với môi trường production, hãy cấu hình thông tin cơ sở dữ liệu trong file `application-prod.properties`
- Không bao giờ commit file `.env` hoặc bất kỳ thông tin nhạy cảm nào lên hệ thống kiểm soát phiên bản
