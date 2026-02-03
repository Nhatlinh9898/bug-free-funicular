# Hướng dẫn nhanh EMBC MarketChain

Tài liệu này hướng dẫn nhanh cách cài đặt và bắt đầu sử dụng EMBC MarketChain.

## Yêu cầu hệ thống

- Hệ điều hành: Linux/macOS/Windows
- Bộ nhớ: Tối thiểu 4GB RAM
- Ổ cứng: Tối thiểu 20GB dung lượng trống
- Kết nối mạng: Băng thông tối thiểu 5Mbps

## Cài đặt nhanh

### Từ mã nguồn

```bash
# 1. Cài đặt các công cụ cần thiết
# Ubuntu/Debian
sudo apt update && sudo apt install -y build-essential git

# 2. Cài đặt Go (phiên bản 1.21+)
wget https://golang.org/dl/go1.21.0.linux-amd64.tar.gz
sudo tar -C /usr/local -xzf go1.21.0.linux-amd64.tar.gz
echo 'export PATH=$PATH:/usr/local/go/bin' >> ~/.bashrc
source ~/.bashrc

# 3. Lấy mã nguồn
mkdir -p ~/go/src/github.com/embc
cd ~/go/src/github.com/embc
git clone https://github.com/embc/marketchain.git
cd marketchain

# 4. Biên dịch
make embc

# 5. Cài đặt vào PATH
sudo cp build/bin/embc /usr/local/bin/
```

### Sử dụng Docker (khuyến nghị)

```bash
# 1. Cài đặt Docker và Docker Compose
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER

# 2. Lấy mã nguồn
mkdir embc-node && cd embc-node
wget https://raw.githubusercontent.com/embc/marketchain/main/docker-compose.yml

# 3. Khởi động node
docker-compose up -d
```

## Khởi động node

### Chế độ đồng bộ đầy đủ (Full node)

```bash
embc --datadir ./data --syncmode full
```

### Chế độ đồng bộ nhanh (Fast sync)

```bash
embc --datadir ./data --syncmode fast
```

### Chế độ light client

```bash
embc --datadir ./data --syncmode light
```

## Tạo ví mới

```bash
# Tạo tài khoản mới
embc account new --datadir ./data

# Liệt kê các tài khoản hiện có
embc account list --datadir ./data
```

## Tương tác với node

### Sử dụng console JavaScript

```bash
embc attach http://localhost:8545
```

### Ví dụ tương tác với console

```javascript
// Lấy số khối hiện tại
eth.blockNumber

// Lấy số dư của tài khoản
eth.getBalance("0xYOUR_ADDRESS")

// Chuyển đổi từ wei sang ether
web3.fromWei(eth.getBalance("0xYOUR_ADDRESS"), "ether")

// Tạo tài khoản mới
personal.newAccount("your_password")
// Mở khóa tài khoản
personal.unlockAccount(eth.accounts[0], "your_password", 300)
// Gửi giao dịch
eth.sendTransaction({from:eth.accounts[0], to:eth.accounts[1], value: web3.toWei(1, "ether")})
```

## Khai thác (Mining)

### Bắt đầu khai thác

```bash
embc --datadir ./data --mine --miner.threads=4 --miner.etherbase=YOUR_ADDRESS
```

### Trong console JavaScript

```javascript
// Bắt đầu khai thác với 4 luồng
miner.start(4)
// Dừng khai thác
miner.stop()
// Kiểm tra trạng thái khai thác
eth.mining
```

## Triển khai hợp đồng thông minh

### Biên dịch hợp đồng

```bash
# Cài đặt solc
npm install -g solc

# Biên dịch hợp đồng
solc --abi --bin SimpleStorage.sol -o build/
```

### Triển khai từ console JavaScript

```javascript
// Đọc ABI và bytecode
var fs = require('fs');
var abi = JSON.parse(fs.readFileSync('build/SimpleStorage.abi'));
var bytecode = '0x' + fs.readFileSync('build/SimpleStorage.bin').toString();

// Tạo đối tượng hợp đồng
var contract = web3.eth.contract(abi);

// Triển khai hợp đồng
var deploy = contract.new({
  from: eth.accounts[0],
  data: bytecode,
  gas: 2000000
}, function (e, contract) {
  if (!e) {
    if (contract.address) {
      console.log("Contract deployed at: " + contract.address);
    }
  }
});
```

## Giám sát node

### Sử dụng API

```bash
# Kiểm tra đồng bộ hóa
curl -X POST --data '{"jsonrpc":"2.0","method":"eth_syncing","params":[],"id":1}' http://localhost:8545

# Lấy thông tin node
curl -X POST --data '{"jsonrpc":"2.0","method":"web3_clientVersion","params":[],"id":1}' http://localhost:8545
```

### Sử dụng geth attach

```bash
embc attach http://localhost:8545
> admin.nodeInfo
> admin.peers
> net.peerCount
> eth.syncing
```

## Xử lý sự cố thường gặp

### Node không đồng bộ

1. Kiểm tra kết nối mạng
2. Đảm bảo cổng 30303 được mở
3. Thử reset và đồng bộ lại:
   ```bash
   embc removedb --datadir ./data
   embc --datadir ./data --syncmode fast
   ```

### Lỗi kết nối RPC

1. Kiểm tra xem node có đang chạy không
2. Đảm bảo cổng RPC (8545) được mở
3. Kiểm tra log để biết thêm chi tiết

## Tiếp theo

- Xem [Tài liệu API](API_REFERENCE.md) để biết thêm chi tiết về các API có sẵn
- Tham khảo [Hướng dẫn triển khai](DEPLOYMENT.md) để triển khai lên môi trường production
- Đóng góp vào dự án bằng cách xem [Hướng dẫn đóng góp](CONTRIBUTING.md)

## Hỗ trợ

- [Tài liệu chính thức](https://docs.embc.org)
- [Diễn đàn cộng đồng](https://forum.embc.org)
- [Kênh Discord](https://discord.gg/embc)
