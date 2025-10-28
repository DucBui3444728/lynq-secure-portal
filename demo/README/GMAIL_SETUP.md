# Hướng dẫn cấu hình Gmail cho ứng dụng

## Bước 1: Tạo App Password cho Gmail

1. Truy cập tài khoản Google của bạn: https://myaccount.google.com/
2. Đảm bảo bạn đã bật **Xác minh 2 bước** (2-Step Verification):
   - Vào **Security** (Bảo mật)
   - Tìm **2-Step Verification** và bật nó lên

3. Tạo App Password:
   - Vào https://myaccount.google.com/apppasswords
   - Hoặc: **Security** > **2-Step Verification** > cuộn xuống dưới > **App passwords**
   - Chọn app: **Mail**
   - Chọn device: **Other (Custom name)** và đặt tên như "Spring Boot Demo"
   - Nhấn **Generate**
   - Copy mật khẩu 16 ký tự được tạo ra (dạng: xxxx xxxx xxxx xxxx)

## Bước 2: Cấu hình application.properties

Mở file `src/main/resources/application.properties` và cập nhật các thông tin sau:

```properties
# Gmail SMTP Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com         # Thay bằng email Gmail của bạn
spring.mail.password=xxxx xxxx xxxx xxxx          # Thay bằng App Password vừa tạo (bỏ khoảng trắng)
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.connectiontimeout=5000
spring.mail.properties.mail.smtp.timeout=5000
spring.mail.properties.mail.smtp.writetimeout=5000

# Email Configuration
mail.from.email=your-email@gmail.com              # Thay bằng email Gmail của bạn
mail.from.name=Demo Application                   # Tên hiển thị khi gửi email
```

### Ví dụ cấu hình:

```properties
spring.mail.username=myapp@gmail.com
spring.mail.password=abcdabcdabcdabcd             # App Password (16 ký tự, không có khoảng trắng)
mail.from.email=myapp@gmail.com
mail.from.name=My Spring Boot App
```

## Bước 3: Kiểm tra

1. Khởi động lại ứng dụng:
   ```bash
   ./gradlew bootRun
   ```

2. Thử đăng ký tài khoản mới để kiểm tra email verification
3. Kiểm tra hộp thư đến của email bạn đăng ký

## Lưu ý quan trọng

### Bảo mật
- **KHÔNG** commit file `application.properties` với thông tin thật lên Git
- Nên sử dụng environment variables hoặc file `.env` cho production
- Thêm `application.properties` vào `.gitignore` nếu chứa thông tin nhạy cảm

### Sử dụng Environment Variables (Khuyến nghị cho Production)

Thay vì hard-code trong file properties, bạn có thể dùng biến môi trường:

```properties
spring.mail.username=${GMAIL_USERNAME}
spring.mail.password=${GMAIL_APP_PASSWORD}
mail.from.email=${GMAIL_FROM_EMAIL}
```

Rồi set biến môi trường:
```bash
# Windows PowerShell
$env:GMAIL_USERNAME="your-email@gmail.com"
$env:GMAIL_APP_PASSWORD="your-app-password"
$env:GMAIL_FROM_EMAIL="your-email@gmail.com"

# Linux/Mac
export GMAIL_USERNAME="your-email@gmail.com"
export GMAIL_APP_PASSWORD="your-app-password"
export GMAIL_FROM_EMAIL="your-email@gmail.com"
```

## Giới hạn của Gmail

- Gmail giới hạn gửi tối đa **500 emails/ngày** cho tài khoản thường
- Gmail Workspace (trả phí): **2000 emails/ngày**
- Có delay nhỏ giữa các email để tránh bị đánh dấu spam

## Xử lý lỗi thường gặp

### Lỗi: "Username and Password not accepted"
- Kiểm tra lại email và App Password
- Đảm bảo đã bật 2-Step Verification
- Đảm bảo App Password không có khoảng trắng

### Lỗi: "Could not connect to SMTP host"
- Kiểm tra kết nối internet
- Kiểm tra firewall có chặn port 587 không
- Thử đổi sang port 465 với SSL:
  ```properties
  spring.mail.port=465
  spring.mail.properties.mail.smtp.ssl.enable=true
  ```

### Email vào Spam
- Yêu cầu người nhận đánh dấu "Not Spam"
- Thêm SPF, DKIM records nếu dùng custom domain
- Tránh gửi quá nhiều email trong thời gian ngắn

## So sánh với Mailgun

| Tính năng | Gmail | Mailgun |
|-----------|-------|---------|
| Giới hạn miễn phí | 500/ngày | 100/ngày (trial) |
| Giá cả | Miễn phí | Trả phí theo số lượng |
| Cấu hình | Đơn giản | Cần API key & domain |
| Độ tin cậy | Cao | Rất cao |
| Phù hợp cho | Development, Small apps | Production, Enterprise |
| Tracking | Hạn chế | Chi tiết (opens, clicks) |
| Email templates | Không | Có |

## Kết luận

Gmail SMTP là giải pháp tốt cho:
- ✅ Development và testing
- ✅ Ứng dụng nhỏ (< 500 users/ngày)
- ✅ Cấu hình nhanh, không cần domain riêng

Nên chuyển sang dịch vụ chuyên nghiệp (Mailgun, SendGrid, AWS SES) khi:
- ❌ Cần gửi > 500 emails/ngày
- ❌ Cần tracking chi tiết
- ❌ Cần email templates phức tạp
- ❌ Cần deliverability cao hơn
