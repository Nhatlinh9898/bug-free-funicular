# Hướng dẫn phát triển EMBC MarketChain

Tài liệu này cung cấp hướng dẫn chi tiết cho các nhà phát triển muốn đóng góp vào EMBC MarketChain.

## Mục lục

1. [Cấu trúc thư mục](#cấu-trúc-thư-mục)
2. [Thiết lập môi trường](#thiết-lập-môi-trường)
3. [Quy trình phát triển](#quy-trình-phát-triển)
4. [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
5. [API](#api)
6. [Gỡ lỗi](#gỡ-lỗi)
7. [Kiểm thử](#kiểm-thử)
8. [Tài liệu tham khảo](#tài-liệu-tham-khảo)

## Cấu trúc thư mục

```
.
├── accounts/         # Quản lý tài khoản và ví
├── cmd/              # Chương trình chính và lệnh CLI
├── common/           # Thư viện dùng chung
├── consensus/        # Cơ chế đồng thuận
├── core/             # Core blockchain
├── eth/              # Giao thức Ethereum
├── ethclient/        # Client Ethereum
├── internal/         # Thư viện nội bộ
├── light/            # Chế độ light client
├── log/              # Ghi log
├── metrics/          # Thu thập số liệu
├── miner/            # Đào block
├── node/             # Node P2P
├── p2p/              # Giao thức P2P
├── params/           # Tham số mạng
├── rpc/              # JSON-RPC API
├── signer/           # Ký giao dịch
├── tests/            # Kiểm thử
└── trie/             # Cấu trúc dữ liệu Merkle Patricia Trie
```

## Thiết lập môi trường

### Yêu cầu

- Go 1.21+
- GCC hoặc Clang
- Git
- Make

### Cài đặt

1. Sao chép mã nguồn:
   ```bash
   git clone https://github.com/embc/marketchain.git
   cd marketchain
   ```

2. Cài đặt phụ thuộc:
   ```bash
   go mod download
   ```

3. Biên dịch:
   ```bash
   make embc
   ```

## Quy trình phát triển

### Tạo nhánh mới

```bash
git checkout -b feature/ten-tinh-nang
```

### Commit code

```bash
# Thêm file đã thay đổi
git add .

# Commit với thông điệp rõ ràng
git commit -m "package: mô tả ngắn gọn"

# Push lên remote
git push origin feature/ten-tinh-nang
```

### Tạo Pull Request

1. Tạo pull request từ nhánh feature của bạn vào nhánh `main`
2. Mô tả rõ các thay đổi
3. Đề cập đến issue liên quan (nếu có)
4. Chờ review từ maintainer

## Kiến trúc hệ thống

### Luồng xử lý giao dịch

1. Nhận giao dịch qua RPC/P2P
2. Xác thực giao dịch
3. Thêm vào pool giao dịch
4. Đào block mới
5. Đồng thuận và thêm vào blockchain

### Đồng bộ hóa

- Đồng bộ đầy đủ (Full sync)
- Đồng bộ nhanh (Fast sync)
- Đồng bộ nhẹ (Light sync)

## API

### JSON-RPC

Các endpoint chính:
- `eth_sendTransaction`: Gửi giao dịch
- `eth_getBalance`: Lấy số dư
- `eth_call`: Gọi hàm read-only
- `eth_getLogs`: Lấy sự kiện

### WebSocket

```javascript
const Web3 = require('web3');
const web3 = new Web3('ws://localhost:8546');

// Theo dõi block mới
web3.eth.subscribe('newBlockHeaders', (error, blockHeader) => {
  if (!error) {
    console.log(blockHeader);
  }
});
```

## Gỡ lỗi

### Chế độ debug

```bash
# Biên dịch với thông tin debug
go build -gcflags="-N -l" ./cmd/embc

# Chạy với log chi tiết
GOLOG_LOG_LEVEL=debug ./embc --verbosity 5
```

### Sử dụng Delve

```bash
# Cài đặt Delve
go install github.com/go-delve/delve/cmd/dlv@latest

# Chạy với Delve
dlv exec ./build/bin/embc -- --datadir=./data
```

## Kiểm thử

### Chạy unit test

```bash
go test ./...
```

### Chạy kiểm thử tích hợp

```bash
make test-integration
```

### Kiểm tra hiệu năng

```bash
cd tests/benchmark
go test -bench=.
```

## Tài liệu tham khảo

- [Go Documentation](https://golang.org/doc/)
- [Ethereum Yellow Paper](https://ethereum.github.io/yellowpaper/paper.pdf)
- [Ethereum Wiki](https://eth.wiki/)
- [Solidity Documentation](https://docs.soliditylang.org/)

## Hỗ trợ

- [Tài liệu chính thức](https://docs.embc.org)
- [Diễn đàn cộng đồng](https://forum.embc.org)
- [Kênh Discord](https://discord.gg/embc)
