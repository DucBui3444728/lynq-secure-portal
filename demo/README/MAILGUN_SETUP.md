# MailGun Setup Instructions

## Bước 1: Kiểm tra thông tin MailGun

1. Đăng nhập vào MailGun Dashboard: https://app.mailgun.com/
2. Vào **Sending** → **Domains**
3. Chọn domain sandbox của bạn

## Bước 2: Lấy API Key

1. Vào **Settings** → **API Keys**
2. Copy **Private API key** (BẮT ĐẦU bằng key-...)
3. **KHÔNG** dùng Public Validation key

## Bước 3: Kiểm tra Domain

1. Domain phải chính xác từ MailGun dashboard
2. Ví dụ: `sandbox123abc456def.mailgun.org`
3. **KHÔNG** có khoảng trắng hoặc ký tự thừa

## Bước 4: Cấu hình From Email

### Với Sandbox Domain (miễn phí):
- Format: `mailgun@YOUR-SANDBOX-DOMAIN.mailgun.org`
- Ví dụ: `mailgun@sandbox123abc456def.mailgun.org`

### Thêm Authorized Recipients (BẮT BUỘC với Sandbox):
1. Trong MailGun dashboard → Chọn domain
2. Vào **Domain Settings** → **Authorized Recipients**
3. Thêm email bạn muốn test (ví dụ: your-email@gmail.com)
4. Xác nhận email từ hộp thư đến

## Bước 5: Cập nhật application.properties

```properties
# MailGun Configuration
mailgun.api.key=YOUR_PRIVATE_API_KEY_HERE
mailgun.domain=YOUR_EXACT_DOMAIN_HERE
mailgun.from.email=mailgun@YOUR_EXACT_DOMAIN_HERE
```

## Kiểm tra lỗi thường gặp:

### Lỗi 401 Unauthorized:
- ✅ Kiểm tra API key có đúng không
- ✅ Đảm bảo dùng Private API key (không phải Public key)
- ✅ Domain chính xác 100% (copy từ dashboard)
- ✅ Không có khoảng trắng thừa trong config

### Lỗi 403 Forbidden:
- ✅ Email người nhận chưa được add vào Authorized Recipients (với sandbox)
- ✅ Kiểm tra from email đúng format

### Lỗi 404 Not Found:
- ✅ Domain sai hoặc không tồn tại
- ✅ Kiểm tra lại domain trong dashboard

## Test MailGun với cURL:

```bash
curl -s --user 'api:YOUR_API_KEY' \
    https://api.mailgun.net/v3/YOUR_DOMAIN/messages \
    -F from='mailgun@YOUR_DOMAIN' \
    -F to='YOUR_EMAIL@gmail.com' \
    -F subject='Test Email' \
    -F text='Testing MailGun API'
```

## Nâng cấp lên Domain thật (tùy chọn):

1. Mua domain của riêng bạn (ví dụ: yourdomain.com)
2. Thêm domain vào MailGun
3. Cấu hình DNS records theo hướng dẫn
4. Verify domain
5. Gửi email không giới hạn mà không cần authorized recipients
