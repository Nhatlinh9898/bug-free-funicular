# Hướng dẫn triển khai EMBC MarketChain

Tài liệu này cung cấp hướng dẫn chi tiết để triển khai EMBC MarketChain trong môi trường production.

## Yêu cầu hệ thống

### Phần cứng tối thiểu
- CPU: 2 cores
- RAM: 4GB
- Ổ cứng: 100GB SSD (tùy thuộc vào kích thước blockchain)
- Băng thông: 10Mbps

### Phần cứng đề xuất
- CPU: 4+ cores
- RAM: 8GB+
- Ổ cứng: 500GB+ SSD
- Băng thông: 100Mbps+

## Cài đặt thủ công

### 1. Cài đặt phụ thuộc

#### Ubuntu/Debian
```bash
sudo apt update
sudo apt install -y build-essential git

# Cài đặt Go
wget https://dl.google.com/go/go1.21.0.linux-amd64.tar.gz
sudo tar -C /usr/local -xzf go1.21.0.linux-amd64.tar.gz
echo 'export PATH=$PATH:/usr/local/go/bin' >> ~/.profile
source ~/.profile
```

### 2. Cài đặt EMBC MarketChain

```bash
# Tải mã nguồn
git clone https://github.com/embc/marketchain.git
cd marketchain

# Biên dịch
make embc

# Cài đặt vào /usr/local/bin
sudo cp build/bin/embc /usr/local/bin/
```

### 3. Cấu hình

Tạo thư mục dữ liệu và cấu hình:
```bash
mkdir -p ~/.embc
```

Tạo file cấu hình `~/.embc/config.toml`:
```toml[Network]
NetworkId = 2024
NoDiscovery = false

[Node]
DataDir = "~/.embc"
HTTPHost = "0.0.0.0"
HTTPPort = 8545
WSHost = "0.0.0.0"
WSPort = 8546

[Miner]
Enabled = false
Etherbase = ""
GasPrice = "1000000000"
```

## Triển khai bằng Docker

### 1. Cài đặt Docker và Docker Compose

```bash
# Cài đặt Docker
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER

# Cài đặt Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/download/v2.20.0/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

### 2. Khởi động node

```bash
docker-compose up -d
```

### 3. Theo dõi log

```bash
docker-compose logs -f
```

## Cấu hình tường lửa

Mở các cổng cần thiết:

```bash
# Cho phép HTTP/HTTPS
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# Cho phép RPC và WebSocket
sudo ufw allow 8545/tcp
sudo ufw allow 8546/tcp

# Cho phép P2P
sudo ufw allow 30303/tcp
sudo ufw allow 30303/udp

# Kích hoạt tường lửa
sudo ufw enable
```

## Cấu hình systemd

Tạo file dịch vụ `/etc/systemd/system/embc.service`:

```ini[Unit]
Description=EMBC MarketChain Node
After=network.target

[Service]
Type=simple
User=embc
WorkingDirectory=/home/embc
ExecStart=/usr/local/bin/embc \
  --datadir /home/embc/.embc \
  --rpc \
  --rpcaddr 0.0.0.0 \
  --rpcport 8545 \
  --ws \
  --wsaddr 0.0.0.0 \
  --wsport 8546 \
  --networkid 2024
Restart=always
RestartSec=3
LimitNOFILE=65536

[Install]
WantedBy=multi-user.target
```

Khởi động dịch vụ:
```bash
sudo systemctl daemon-reload
sudo systemctl enable embc.service
sudo systemctl start embc.service
```

## Sao lưu và khôi phục

### Sao lưu dữ liệu

```bash
# Tạo bản sao lưu
rsync -avz ~/.embc/ /backup/embc-backup-$(date +%Y%m%d)

# Nén thư mục sao lưu
tar -czf embc-backup-$(date +%Y%m%d).tar.gz /backup/embc-backup-$(date +%Y%m%d)
```

### Khôi phục từ bản sao lưu

```bash
# Giải nén bản sao lưu
tar -xzf embc-backup-20230610.tar.gz -C /tmp

# Sao chép dữ liệu
rsync -avz /tmp/backup/embc-backup-20230610/ ~/.embc/
```

## Nâng cấp

1. Dừng dịch vụ:
   ```bash
   sudo systemctl stop embc.service
   ```

2. Sao lưu dữ liệu

3. Cập nhật mã nguồn:
   ```bash
   cd /path/to/marketchain
   git pull origin main
   make embc
   sudo cp build/bin/embc /usr/local/bin/
   ```

4. Khởi động lại dịch vụ:
   ```bash
   sudo systemctl start embc.service
   ```

## Giám sát

### Sử dụng Prometheus và Grafana

1. Cài đặt Prometheus và Grafana
2. Cấu hình Prometheus để thu thập metrics từ EMBC node
3. Tạo dashboard Grafana để hiển thị các chỉ số hiệu suất

### Các chỉ số cần giám sát

- Sử dụng CPU và RAM
- Dung lượng ổ đĩa
- Số lượng peer kết nối
- Tốc độ đồng bộ
- Số lượng giao dịch
- Kích thước blockchain

## Xử lý sự cố

### Node không đồng bộ

```bash
# Kiểm tra trạng thái đồng bộ
curl -X POST --data '{"jsonrpc":"2.0","method":"eth_syncing","params":[],"id":1}' http://localhost:8545

# Đồng bộ lại từ đầu (nếu cần)
embc removedb --datadir ~/.embc
embc --datadir ~/.embc --syncmode "full"
```

### Lỗi kết nối

```bash
# Kiểm tra log
tail -f ~/.embc/embc.log

# Kiểm tra kết nối mạng
netstat -tulpn | grep embc
```

## Bảo mật

1. Luôn cập nhật lên phiên bản mới nhất
2. Sử dụng tường lửa để giới hạn truy cập
3. Không chạy node với quyền root
4. Sử dụng xác thực cho RPC/WS
5. Theo dõi log thường xuyên

## Hỗ trợ

Nếu gặp vấn đề khi triển khai, vui lòng:
1. Kiểm tra log tại `~/.embc/embc.log`
2. Tìm kiếm các vấn đề đã biết tại [GitHub Issues](https://github.com/embc/marketchain/issues)
3. Tạo issue mới nếu chưa được giải quyết
