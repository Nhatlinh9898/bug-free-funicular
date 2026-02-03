# Nhật ký thay đổi (Changelog)

Tất cả các thay đổi đáng chú ý của dự án EMBC MarketChain sẽ được ghi lại trong tệp này.

Định dạng dựa trên [Keep a Changelog](https://keepachangelog.com/vi/1.0.0/),
và dự án này tuân thủ [Quy ước Phiên bản Ngữ nghĩa](https://semver.org/spec/v2.0.0.html).

## [Chưa phát hành]
### Thêm mới (Added)
- Tài liệu hướng dẫn triển khai (DEPLOYMENT.md)
- Hướng dẫn phát triển (DEVELOPER_GUIDE.md)
- Tài liệu tham khảo API (API_REFERENCE.md)
- Hướng dẫn nhanh (QUICKSTART.md)
- Cập nhật chính sách bảo mật (SECURITY.md)
- Hướng dẫn đóng góp (CONTRIBUTING.md)
- Cập nhật README với thông tin dự án

### Thay đổi (Changed)
- Cập nhật cấu hình mặc định cho môi trường phát triển
- Cải thiện tài liệu hướng dẫn cài đặt và sử dụng
- Tối ưu hóa cấu hình Docker cho môi trường production

## [1.1.0] - 2025-06-10
### Thêm mới (Added)
- Fork từ Go Ethereum (geth)
- Đổi tên dự án thành EMBC MarketChain
- Cập nhật hệ thống build để tạo file thực thi 'embc'
- Thêm cấu hình tùy chỉnh cho các trường hợp sử dụng thương mại điện tử
- Cập nhật tài liệu và giấy phép

### Thay đổi (Changed)
- Cấu hình RPC mặc định cho phép tất cả các máy chủ (cho mục đích phát triển)
- Cập nhật số phiên bản lên 1.0.0
- Điều chỉnh cấu hình node để tối ưu hiệu suất cho thương mại điện tử

### Đã xóa (Removed)
- Các cấu hình không cần thiết cho mạng chính Ethereum
- Các tệp kiểm thử dư thừa

## [1.0.0] - 2025-06-01
### Thêm mới (Added)
- Phát hành phiên bản đầu tiên của EMBC MarketChain
