# Hướng dẫn đóng góp cho EMBC Gemma

Cảm ơn bạn đã quan tâm đến việc đóng góp cho EMBC Gemma! Tài liệu này sẽ hướng dẫn bạn cách đóng góp vào dự án một cách hiệu quả.

## 📋 Trước khi bắt đầu

1. Đảm bảo bạn đã đọc và đồng ý với [Mã ứng xử](CODE_OF_CONDUCT.md) của chúng tôi.
2. Kiểm tra [vấn đề hiện có](https://github.com/embc-vn/embc-gemma/issues) để tránh trùng lặp.

## 🛠 Thiết lập môi trường phát triển

1. **Fork** repository này về tài khoản GitHub của bạn
2. **Clone** repository đã fork:
   ```bash
   git clone https://github.com/your-username/embc-gemma.git
   cd embc-gemma
   ```

3. **Thiết lập môi trường ảo** (khuyến nghị):
   ```bash
   python -m venv .venv
   # Trên Windows:
   .\.venv\Scripts\activate
   # Trên Linux/macOS:
   # source .venv/bin/activate
   ```

4. **Cài đặt phụ thuộc phát triển**:
   ```bash
   pip install -r requirements-dev.txt
   ```

5. **Cài đặt pre-commit hooks** (tùy chọn nhưng khuyến khích):
   ```bash
   pre-commit install
   ```

## 🔧 Quy trình làm việc

1. Tạo một nhánh mới cho tính năng/sửa lỗi của bạn:
   ```bash
   git checkout -b feature/ten-tinh-nang-moi
   # hoặc
   git checkout -b bugfix/ten-loi-can-sua
   ```

2. Thực hiện các thay đổi của bạn

3. Chạy kiểm tra tự động:
   ```bash
   # Kiểm tra định dạng code
   black .
   
   # Kiểm tra lỗi cú pháp và style
   flake8
   
   # Chạy các bài test
   pytest
   ```

4. Commit các thay đổi của bạn:
   ```bash
   git add .
   git commit -m "Mô tả ngắn gọn về thay đổi"
   ```

5. Đẩy thay đổi lên repository của bạn:
   ```bash
   git push origin tên-nhánh-của-bạn
   ```

6. Tạo Pull Request (PR) từ nhánh của bạn đến nhánh `main` của repository gốc.

## 📝 Hướng dẫn viết code

- Tuân thủ [PEP 8](https://www.python.org/dev/peps/pep-0008/) cho code Python
- Viết docstring theo chuẩn Google style cho tất cả các hàm/class
- Thêm kiểu dữ liệu (type hints) cho tất cả các tham số và giá trị trả về
- Giữ các commit nhỏ và tập trung vào một thay đổi cụ thể
- Viết thông báo commit rõ ràng và mô tả

## 🧪 Kiểm thử

- Viết test cho mọi tính năng mới
- Đảm bảo tất cả các test đều pass trước khi tạo PR
- Kiểm tra độ phủ code (coverage) và cố gắng duy trì trên 80%

## 📚 Tài liệu

- Cập nhật tài liệu liên quan khi thay đổi API
- Thêm ví dụ sử dụng nếu cần thiết
- Đảm bảo tất cả các hàm public đều có docstring đầy đủ

## 🤝 Quy trình xem xét code

- Mọi PR cần được review bởi ít nhất một người bảo trì
- Các cuộc thảo luận nên được thực hiện một cách tôn trọng và xây dựng
- Hãy phản hồi kịp thời với các nhận xét

## 📬 Các vấn đề và yêu cầu tính năng

- Sử dụng template issue có sẵn khi báo cáo lỗi hoặc yêu cầu tính năng mới
- Cung cấp đủ thông tin để có thể tái tạo vấn đề
- Đề xuất giải pháp nếu có thể

## 🙏 Cảm ơn!

Cảm ơn bạn đã dành thời gian đóng góp cho EMBC Gemma! Sự đóng góp của bạn giúp cải thiện dự án cho tất cả mọi người.
