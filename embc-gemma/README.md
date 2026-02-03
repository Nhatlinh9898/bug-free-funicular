# EMBC Gemma Integration

Thư viện tích hợp Gemma - Mô hình ngôn ngữ lớn mã nguồn mở<div align="center">
  <h1>EMBC Gemma</h1>
  <p>Mở rộng khả năng xử lý ngôn ngữ tự nhiên với mô hình ngôn ngữ Gemma trong hệ thống EMBC</p>
  
  [![Python 3.11+](https://img.shields.io/badge/python-3.11%2B-blue.svg)](https://www.python.org/downloads/)
  [![License](https://img.shields.io/badge/License-Apache%202.0-green.svg)](https://opensource.org/licenses/Apache-2.0)
  [![EMBC](https://img.shields.io/badge/EMBC-Project-blueviolet)](https://embc.vn)
</div>

## 🚀 Giới thiệu

EMBC Gemma là tích hợp thư viện Gemma - mô hình ngôn ngữ nhỏ gọn, hiệu quả của Google vào hệ thống EMBC, giúp tăng cường khả năng xử lý ngôn ngữ tự nhiên cho các ứng dụng doanh nghiệp.

## ✨ Tính năng chính

- Hỗ trợ đa nền tảng (Windows, Linux, macOS)
- Tích hợp dễ dàng với các ứng dụng Python hiện có
- Hỗ trợ xử lý ngôn ngữ tự nhiên tiên tiến
- Tối ưu hóa hiệu suất với JAX và Flax
- Quản lý phụ thuộc tự động

## 🛠️ Yêu cầu hệ thống

- Python 3.11 hoặc cao hơn
- RAM: Tối thiểu 8GB (khuyến nghị 16GB+)
- Disk: Tối thiểu 2GB trống
- Hệ điều hành: Windows 10/11, Linux, hoặc macOS

## 🚀 Bắt đầu nhanh

### Cài đặt tự động (Windows)

1. Tải về mã nguồn
2. Chạy file `setup.bat`
3. Làm theo hướng dẫn trên màn hình

### Cài đặt thủ công

1. **Tạo môi trường ảo**:
   ```bash
   python -m venv .venv
   source .venv/bin/activate  # Trên Linux/macOS
   .\.venv\Scripts\activate  # Trên Windows
   ```

2. **Cài đặt các phụ thuộc**:
   ```bash
   pip install --upgrade pip
   python setup_dependencies.py
   ```

## 🧪 Kiểm tra cài đặt

Chạy lệnh sau để kiểm tra xem mọi thứ đã hoạt động chưa:

```bash
python -c "import embc_gemma; print('EMBC Gemma đã sẵn sàng!')"
```

## 📁 Cấu trúc thư mục

```
embc-gemma/
├── .venv/               # Môi trường ảo Python
├── src/                 # Mã nguồn chính
│   ├── embc_gemma/      # Gói chính
│   └── examples/        # Ví dụ sử dụng
├── tests/               # Kiểm thử
├── requirements.txt     # Các phụ thuộc dự án
├── setup_dependencies.py # Script cài đặt
└── setup.bat           # Tự động hóa cài đặt (Windows)
```

## 🤝 Đóng góp

Chúng tôi luôn chào đón các đóng góp từ cộng đồng! Hãy xem [Hướng dẫn đóng góp](CONTRIBUTING.md) để biết thêm chi tiết.

## 📜 Giấy phép

Dự án này được cấp phép theo giấy phép Apache 2.0 - xem file [LICENSE](LICENSE) để biết thêm chi tiết.

## 📞 Liên hệ

- Email: support@embc.vn
- Website: [https://embc.vn](https://embc.vn)

---

<div align="center">
  <p>Được phát triển bởi <a href="https://embc.vn">EMBC Team</a> với ❤️</p>
</div>

## 🚀 Cài đặt

1. **Cài đặt Python 3.11+**
   - Tải từ [trang chủ Python](https://www.python.org/downloads/)
   - Nhớ chọn "Add Python to PATH" khi cài đặt

2. **Cài đặt các thư viện cần thiết**
   ```bash
   # Từ thư mục gốc của dự án
   python setup_dependencies.py
   ```

3. **Tải mô hình**
   - Tải các trọng số mô hình từ [Gemma](https://ai.google.dev/gemma)
   - Đặt các file mô hình vào thư mục `models/`

## 🛠 Sử dụng

```python
from embc_gemma import GemmaWrapper

# Khởi tạo mô hình
model = GemmaWrapper(model_size='2b')  # hoặc '7b' cho phiên bản lớn hơn

# Tạo văn bản
text = model.generate("Xin chào, tôi là")
print(text)
```

## 📂 Cấu trúc thư mục

```
embc-gemma/
├── src/                    # Mã nguồn chính
├── models/                 # Chứa các mô hình đã tải về
├── examples/               # Các ví dụ sử dụng
├── docs/                   # Tài liệu
└── setup_dependencies.py   # Script cài đặt tự động
```

## 🤝 Đóng góp

Mọi đóng góp đều được chào đón! Vui lòng đọc [Hướng dẫn đóng góp](./CONTRIBUTING.md) trước khi tạo pull request.

## 📄 Giấy phép

Dự án này sử dụng giấy phép Apache 2.0. Xem file [LICENSE](./LICENSE) để biết thêm chi tiết.

---

*Dự án này là một phần của hệ sinh thái EMBC - Phát triển bởi đội ngũ EMBC*
