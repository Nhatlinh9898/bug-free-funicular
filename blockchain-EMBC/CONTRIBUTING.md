# Hướng dẫn đóng góp cho EMBC MarketChain

Cảm ơn bạn đã quan tâm đến việc đóng góp cho EMBC MarketChain! Tài liệu này sẽ hướng dẫn bạn cách đóng góp vào dự án một cách hiệu quả.

## Bắt đầu nhanh

1. **Báo cáo lỗi** bằng cách tạo issue mới
2. **Đề xuất tính năng** mới thông qua issue
3. **Gửi pull request** để đóng góp code

## Quy trình làm việc

1. Fork repository
2. Tạo nhánh mới từ `main`
3. Commit các thay đổi
4. Push lên nhánh của bạn
5. Tạo Pull Request

## Quy ước code

### Ngôn ngữ Go

- Tuân thủ [Effective Go](https://golang.org/doc/effective_go.html)
- Sử dụng `go fmt` để định dạng code
- Viết test cho các chức năng mới
- Document rõ ràng các hàm và kiểu dữ liệu

### Commit message

- Dạng: `package: mô tả ngắn`
- Dòng đầu tiên tối đa 50 ký tự
- Để trống dòng thứ hai
- Mô tả chi tiết từ dòng thứ ba

Ví dụ:
```
core: thêm xử lý lỗi cho RPC

- Thêm kiểm tra lỗi khi kết nối RPC
- Cập nhật tài liệu API
- Sửa lỗi định dạng JSON
```

## Kiểm thử

Chạy tất cả test:
```bash
go test ./...
```

Chạy test với coverage:
```bash
go test -coverprofile=coverage.out ./...
go tool cover -html=coverage.out
```

## Quy trình review code

1. Tất cả các thay đổi phải được review
2. Cần ít nhất 1 approval từ maintainer
3. CI phải pass tất cả các bước kiểm tra
4. Cập nhật tài liệu nếu cần thiết

## Báo cáo lỗi

Khi báo cáo lỗi, vui lòng cung cấp:
- Phiên bản EMBC MarketChain
- Bước để tái tạo lỗi
- Thông báo lỗi (nếu có)
- Môi trường chạy (OS, phiên bản Go, ...)

## Hỗ trợ

Nếu bạn cần hỗ trợ, vui lòng:
1. Kiểm tra tài liệu
2. Tìm kiếm các issue đã có
3. Tạo issue mới nếu chưa được giải quyết

## Mã nguồn mở

EMBC MarketChain sử dụng giấy phép LGPL-3.0. Bằng cách đóng góp vào dự án, bạn đồng ý cấp quyền sử dụng đóng góp của mình theo giấy phép này.
