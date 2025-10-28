# Chuyển đổi từ Mailgun sang Gmail - Tóm tắt thay đổi

## 📋 Tổng quan

Dự án đã được chuyển đổi từ sử dụng **Mailgun API** sang **Gmail SMTP** để gửi email.

## 🔄 Các thay đổi đã thực hiện

### 1. **EmailService.java** 
- ❌ Xóa: `RestTemplate`, `HttpHeaders`, `HttpEntity`, `MultiValueMap`
- ✅ Thêm: `JavaMailSender`, `SimpleMailMessage`
- ✅ Thay đổi: Sử dụng Spring Mail thay vì Mailgun REST API
- ✅ Cập nhật: Các comment từ "MailGun" sang "Gmail SMTP"

### 2. **application.properties**
- ❌ Xóa cấu hình Mailgun:
  ```properties
  mailgun.api.key=...
  mailgun.domain=...
  mailgun.from.email=...
  ```
  
- ✅ Thêm cấu hình Gmail SMTP:
  ```properties
  spring.mail.host=smtp.gmail.com
  spring.mail.port=587
  spring.mail.username=your-email@gmail.com
  spring.mail.password=your-app-password
  spring.mail.properties.mail.smtp.auth=true
  spring.mail.properties.mail.smtp.starttls.enable=true
  # ... và các cấu hình SMTP khác
  
  mail.from.email=your-email@gmail.com
  mail.from.name=Demo Application
  ```

### 3. **build.gradle**
- ℹ️ Không thay đổi (dependency `spring-boot-starter-mail` đã có sẵn)
- ℹ️ Có thể xóa dependency `com.mashape.unirest:unirest-java:1.4.9` nếu không dùng cho mục đích khác

## 📝 Các file mới được tạo

1. **GMAIL_SETUP.md** - Hướng dẫn chi tiết cách cấu hình Gmail
2. **application.properties.example** - File mẫu cấu hình
3. **MIGRATION_SUMMARY.md** - File này

## ✅ Bước tiếp theo

### Bước 1: Tạo App Password cho Gmail

1. Truy cập: https://myaccount.google.com/apppasswords
2. Bật 2-Step Verification (nếu chưa có)
3. Tạo App Password cho ứng dụng
4. Copy mật khẩu 16 ký tự

### Bước 2: Cập nhật application.properties

Mở `src/main/resources/application.properties` và cập nhật:

```properties
spring.mail.username=your-actual-email@gmail.com
spring.mail.password=abcdabcdabcdabcd  # 16 ký tự App Password
mail.from.email=your-actual-email@gmail.com
```

### Bước 3: Khởi động và kiểm tra

```powershell
./gradlew bootRun
```

Thử đăng ký tài khoản mới để kiểm tra email verification.

## 🔒 Lưu ý bảo mật

⚠️ **QUAN TRỌNG**: Không commit thông tin nhạy cảm lên Git!

### Khuyến nghị:

1. Thêm vào `.gitignore`:
   ```
   application.properties
   ```

2. Sử dụng file mẫu để tracking:
   ```
   application.properties.example
   ```

3. Sử dụng environment variables cho production:
   ```properties
   spring.mail.username=${GMAIL_USERNAME}
   spring.mail.password=${GMAIL_APP_PASSWORD}
   ```

## 📊 So sánh trước và sau

| Tiêu chí | Mailgun | Gmail |
|----------|---------|-------|
| **API** | REST API (HTTP) | SMTP Protocol |
| **Dependencies** | RestTemplate, Unirest | Spring Mail (JavaMailSender) |
| **Cấu hình** | API Key + Domain | Username + App Password |
| **Giới hạn** | 100 emails/ngày (free trial) | 500 emails/ngày |
| **Độ phức tạp** | Trung bình | Đơn giản |
| **Chi phí** | Trả phí sau trial | Miễn phí |

## 🎯 Ưu điểm của Gmail

- ✅ Miễn phí hoàn toàn
- ✅ Cấu hình đơn giản hơn
- ✅ Không cần domain riêng
- ✅ Phù hợp cho development và small projects
- ✅ Độ tin cậy cao (Gmail infrastructure)

## ⚠️ Hạn chế của Gmail

- ❌ Giới hạn 500 emails/ngày (tài khoản thường)
- ❌ Không có email tracking chi tiết
- ❌ Không có template engine
- ❌ Có thể bị spam filter nếu gửi nhiều

## 🔧 Troubleshooting

### Email không gửi được?

1. **Kiểm tra log trong console**
2. **Verify email/password** trong application.properties
3. **Kiểm tra firewall** (port 587 phải mở)
4. **Thử port 465** với SSL nếu 587 không hoạt động

### Email vào spam?

1. Yêu cầu người nhận đánh dấu "Not Spam"
2. Giảm tần suất gửi email
3. Cải thiện nội dung email

## 📚 Tài liệu tham khảo

- [Spring Boot Email Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/messaging.html#messaging.email)
- [Gmail SMTP Settings](https://support.google.com/mail/answer/7126229)
- [Google App Passwords](https://support.google.com/accounts/answer/185833)

---

**Tạo ngày**: 2025-10-22  
**Phiên bản**: 1.0  
**Trạng thái**: ✅ Hoàn thành
