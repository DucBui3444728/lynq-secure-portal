# HƯỚNG DẪN SỬA LỖI 401 UNAUTHORIZED VỚI MAILGUN

## Vấn đề hiện tại:
Error: `401 Unauthorized on POST request for "https://api.mailgun.net/v3/sandboxb15c3fb06f2b4d7aa5b0037de0896cd.mailgun.org/messages"`

## Nguyên nhân:
1. API Key không đúng hoặc đã hết hạn
2. Domain không chính xác
3. Cách xác thực không đúng format

## Các bước khắc phục:

### Bước 1: Lấy thông tin chính xác từ MailGun Dashboard

1. **Đăng nhập MailGun**: https://app.mailgun.com/
2. **Lấy Domain**:
   - Vào **Sending** → **Domains**
   - Click vào domain sandbox của bạn
   - Copy CHÍNH XÁC domain name (ví dụ: `sandbox123abc.mailgun.org`)
   
3. **Lấy API Key**:
   - Vào **Settings** → **API Keys** 
   - Tìm "Private API key"
   - Click "Copy" để copy toàn bộ key
   - Key thường có format: `xxxxxxxxxxxxxxxxxxxxxxxx-xxxxxxxx-xxxxxxxx`

### Bước 2: Thêm Authorized Recipients (BẮT BUỘC với Sandbox)

1. Vào domain của bạn trong dashboard
2. Click vào tab **Authorized Recipients**
3. Nhập email bạn muốn test (ví dụ: youremail@gmail.com)
4. Click **Add**
5. Kiểm tra hộp thư email đó và click link xác nhận

### Bước 3: Cập nhật application.properties

```properties
# MailGun Configuration - COPY CHÍNH XÁC TỪ MAILGUN DASHBOARD
mailgun.api.key=PASTE_YOUR_PRIVATE_API_KEY_HERE
mailgun.domain=PASTE_YOUR_EXACT_DOMAIN_HERE
mailgun.from.email=mailgun@PASTE_YOUR_EXACT_DOMAIN_HERE
```

**Ví dụ cụ thể:**
```properties
mailgun.api.key=abc123def456ghi789jkl012mno345pq-12345678-90abcdef
mailgun.domain=sandbox1a2b3c4d5e6f.mailgun.org
mailgun.from.email=mailgun@sandbox1a2b3c4d5e6f.mailgun.org
```

### Bước 4: Kiểm tra cấu hình

Sau khi chạy lại ứng dụng, truy cập:
```
http://localhost:8080/api/test/mailgun-config
```

Kiểm tra xem domain và from email có đúng không.

### Bước 5: Test gửi email

```
POST http://localhost:8080/api/test/send-email?email=YOUR_AUTHORIZED_EMAIL@gmail.com
```

### Bước 6: Test bằng cURL (để chắc chắn)

Mở PowerShell và chạy:

```powershell
$API_KEY = "YOUR_API_KEY"
$DOMAIN = "YOUR_DOMAIN"
$TO_EMAIL = "YOUR_AUTHORIZED_EMAIL"

$pair = "api:$API_KEY"
$bytes = [System.Text.Encoding]::ASCII.GetBytes($pair)
$base64 = [System.Convert]::ToBase64String($bytes)

$headers = @{
    "Authorization" = "Basic $base64"
}

$body = @{
    from = "mailgun@$DOMAIN"
    to = $TO_EMAIL
    subject = "Test"
    text = "Test message"
}

Invoke-RestMethod -Uri "https://api.mailgun.net/v3/$DOMAIN/messages" -Method Post -Headers $headers -Body $body
```

## Checklist:

- [ ] API Key được copy chính xác từ MailGun dashboard (Private API key)
- [ ] Domain được copy chính xác không có khoảng trắng thừa
- [ ] From email match với domain (mailgun@YOUR-DOMAIN)
- [ ] Email nhận được thêm vào Authorized Recipients
- [ ] Email nhận đã verify link trong hộp thư đến
- [ ] Restart lại Spring Boot application sau khi update config
- [ ] Test endpoint `/api/test/mailgun-config` trả về đúng thông tin

## Lưu ý quan trọng:

1. **Sandbox domain** (miễn phí) chỉ cho gửi đến Authorized Recipients
2. **Private API key** khác với Public API key - đừng nhầm lẫn
3. Domain phải **CHÍNH XÁC 100%** - một ký tự sai cũng không được
4. API key có thể bị hết hạn hoặc revoke - kiểm tra trong dashboard

## Nếu vẫn lỗi 401:

1. Tạo một API key mới trong MailGun dashboard
2. Xóa và tạo lại domain sandbox
3. Thử với một email service khác (SendGrid, AWS SES) nếu MailGun không hoạt động
