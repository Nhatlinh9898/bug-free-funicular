# Tài liệu tham khảo API EMBC MarketChain

Tài liệu này mô tả các API có sẵn trong EMBC MarketChain, bao gồm JSON-RPC và WebSocket APIs.

## Mục lục

1. [Tổng quan](#tổng-quan)
2. [JSON-RPC API](#json-rpc-api)
   - [eth_*](#eth-methods)
   - [net_*](#net-methods)
   - [web3_*](#web3-methods)
   - [debug_*](#debug-methods)
   - [personal_*](#personal-methods)
3. [WebSocket API](#websocket-api)
4. [HTTP Headers](#http-headers)
5. [Mã lỗi](#mã-lỗi)
6. [Ví dụ](#ví-dụ)

## Tổng quan

EMBC MarketChain cung cấp các API thông qua giao thức JSON-RPC và WebSocket. Các API này tương thích với Ethereum JSON-RPC API với một số mở rộng đặc biệt cho EMBC MarketChain.

### Kết nối

- **HTTP Endpoint**: `http://localhost:8545` (mặc định)
- **WebSocket Endpoint**: `ws://localhost:8546` (mặc định)
- **IPC Endpoint**: `~/.embc/embc.ipc` (Unix) hoặc `\\\\.\\pipe\\embc.ipc` (Windows)

## JSON-RPC API

### Phương thức eth_*

#### eth_blockNumber
Trả về số khối mới nhất.

**Tham số**: Không có

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "eth_blockNumber",
  "params": []
}
```

#### eth_getBalance
Trả về số dư của tài khoản theo địa chỉ.

**Tham số**:
1. `DATA`, 20 byte - Địa chỉ cần kiểm tra số dư
2. `QUANTITY|TAG` - Số khối, hoặc "latest", "earliest", "pending"

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "eth_getBalance",
  "params": ["0x407d73d8a49eeb85d32cf465507dd71d507100c1", "latest"]
}
```

#### eth_sendTransaction
Tạo giao dịch mới.

**Tham số**:
1. `Object` - Đối tượng giao dịch:
   - `from`: `DATA`, 20 byte - Địa chỉ gửi
   - `to`: `DATA`, 20 byte - Địa chỉ nhận (để tạo hợp đồng mới: "0x")
   - `gas`: `QUANTITY` - (tùy chọn) Gas cung cấp
   - `gasPrice`: `QUANTITY` - (tùy chọn) Giá gas
   - `value`: `QUANTITY` - (tùy chọn) Giá trị gửi đi
   - `data`: `DATA` - (tùy chọn) Dữ liệu giao dịch
   - `nonce`: `QUANTITY` - (tùy chọn) Số nonce

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "eth_sendTransaction",
  "params": [{
    "from": "0xb60e8dd61c5d32be8058bb8eb970870f07233155",
    "to": "0xd46e8dd67c5d32be8058bb8eb970870f07244567",
    "gas": "0x76c0",
    "gasPrice": "0x9184e72a000",
    "value": "0x9184e72a",
    "data": "0xd46e8dd67c5d32be8d46e8dd67c5d32be8058bb8eb970870f072445675058bb8eb970870f072445675"
  }]
}
```

### Phương thức net_*

#### net_version
Trả về ID mạng hiện tại.

**Tham số**: Không có

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "net_version",
  "params": []
}
```

### Phương thức web3_*

#### web3_clientVersion
Trả về phiên bản client hiện tại.

**Tham số**: Không có

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "web3_clientVersion",
  "params": []
}
```

### Phương thức debug_*

#### debug_traceTransaction
Trả về thông tin gỡ lỗi chi tiết về một giao dịch.

**Tham số**:
1. `DATA`, 32 byte - Hash của giao dịch
2. `Object` - Tùy chọn gỡ rối

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "debug_traceTransaction",
  "params": ["0x123...", {"tracer": "callTracer"}]
}
```

### Phương thức personal_*

#### personal_newAccount
Tạo tài khoản mới.

**Tham số**:
1. `String` - Mật khẩu

**Ví dụ**:
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "personal_newAccount",
  "params": ["password"]
}
```

## WebSocket API

EMBC MarketChain hỗ trợ đăng ký sự kiện thông qua WebSocket. Các sự kiện phổ biến:

### Sự kiện newHeads
Theo dõi các block mới được đào.

**Ví dụ**:
```javascript
const Web3 = require('web3');
const web3 = new Web3('ws://localhost:8546');

const subscription = web3.eth.subscribe('newBlockHeaders', (error, blockHeader) => {
  if (!error) {
    console.log('New block:', blockHeader.number);
  } else {
    console.error(error);
  }
});

// Hủy đăng ký
// subscription.unsubscribe();
```

### Sự kiện logs
Lọc và theo dõi các sự kiện log.

**Ví dụ**:
```javascript
const subscription = web3.eth.subscribe('logs', {
  address: '0x123...', // Địa chỉ hợp đồng
  topics: ['0x123...'] // Chủ đề sự kiện
}, (error, log) => {
  if (!error) {
    console.log('New log:', log);
  }
});
```

## HTTP Headers

Khi gọi API qua HTTP, bạn có thể sử dụng các headers sau:

- `Content-Type`: `application/json` (bắt buộc)
- `Authorization`: `Basic <credentials>` (nếu bật xác thực)
- `X-Requested-With`: `XMLHttpRequest`

## Mã lỗi

| Mã | Mô tả |
|----|--------|
| -32600 | Yêu cầu không hợp lệ |
| -32601 | Phương thức không tìm thấy |
| -32602 | Tham số không hợp lệ |
| -32603 | Lỗi nội bộ |
| -32000 | Dữ liệu không hợp lệ |
| -32001 | Tài nguyên không tìm thấy |
| -32002 | Tài nguyên không khả dụng |
| -32003 | Giao dịch bị từ chối |

## Ví dụ

### Sử dụng web3.js

```javascript
const Web3 = require('web3');
const web3 = new Web3('http://localhost:8545');

// Lấy số khối hiện tại
web3.eth.getBlockNumber().then(console.log);

// Gửi giao dịch
web3.eth.sendTransaction({
  from: '0x...',
  to: '0x...',
  value: web3.utils.toWei('1', 'ether')
}).then(console.log);

// Gọi hàm trong hợp đồng
const contract = new web3.eth.Contract(abi, contractAddress);
contract.methods.balanceOf('0x...').call().then(console.log);
```

### Sử dụng curl

```bash
# Lấy số khối hiện tại
curl -X POST --data '{"jsonrpc":"2.0","method":"eth_blockNumber","params":[],"id":1}' http://localhost:8545

# Gửi giao dịch
curl -X POST --data '{"jsonrpc":"2.0","method":"eth_sendTransaction","params":[{"from":"0x...","to":"0x...","value":"0x..."}],"id":1}' http://localhost:8545
```

### Sử dụng web3.py

```python
from web3 import Web3

w3 = Web3(Web3.HTTPProvider('http://localhost:8545'))

# Lấy số khối hiện tại
print(w3.eth.block_number)


# Gửi giao dịch
tx_hash = w3.eth.send_transaction({
    'from': '0x...',
    'to': '0x...',
    'value': w3.to_wei(1, 'ether')
})

# Chờ giao dịch được đưa vào block
tx_receipt = w3.eth.wait_for_transaction_receipt(tx_hash)
print(tx_receipt)
```

## Giới hạn tốc độ (Rate Limiting)

Mặc định, EMBC MarketChain không giới hạn tốc độ gọi API. Tuy nhiên, trong môi trường production, bạn nên cấu hình giới hạn tốc độ phù hợp với tài nguyên hệ thống.

## Bảo mật

1. Luôn sử dụng HTTPS/WebSocket Secure (WSS) trong môi trường production
2. Kích hoạt xác thực cho các API nhạy cảm
3. Giới hạn địa chỉ IP được phép kết nối đến RPC/WS endpoints
4. Cập nhật thường xuyên lên phiên bản mới nhất để nhận các bản vá bảo mật

## Hỗ trợ

Nếu bạn gặp bất kỳ vấn đề nào khi sử dụng API, vui lòng:
1. Kiểm tra log của node
2. Xác minh rằng node đã đồng bộ đầy đủ
3. Kiểm tra kết nối mạng
4. Tạo issue mới trên [GitHub](https://github.com/embc/marketchain/issues) nếu vấn đề chưa được báo cáo
