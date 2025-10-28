# Spring Boot Authentication & Authorization System - API Documentation

Hệ thống quản lý người dùng với chức năng đăng nhập, đăng ký, xác thực email và phân quyền sử dụng Spring Boot, H2 Database, JWT và MailGun.

## 📋 Tính năng chính

### 1. Xác thực (Authentication)
- **Đăng ký (Register)**: Người dùng tự đăng ký tài khoản, nhận email xác thực
- **Xác thực Email (Verify)**: Kích hoạt tài khoản bằng mã xác thực
- **Đăng nhập (Login)**: Xác thực bằng username và password, trả về JWT token

### 2. Phân quyền (Authorization)
Hệ thống hỗ trợ 4 nhóm người dùng:
- **ADMIN**: Quản trị viên - có quyền quản lý người dùng
- **TOP_SECRET**: Bí mật tuyệt đối
- **SECRET**: Bí mật  
- **UNCLASSIFIED**: Không phân loại (mặc định cho user đăng ký)

### 3. Admin Console (Chỉ dành cho ADMIN)
#### 3.1 Add User - Thêm người dùng
- Admin nhập username, email, và group
- Hệ thống tự động tạo mật khẩu ngẫu nhiên
- Gửi email với thông tin đăng nhập đến người dùng
- User được tạo bởi admin tự động active, không cần verify

#### 3.2 Modify User - Chỉnh sửa người dùng
- Thay đổi nhóm (group) của người dùng

#### 3.3 Delete User - Xóa người dùng
- Xóa vĩnh viễn người dùng khỏi hệ thống

### 4. Bảo mật
- Mật khẩu được hash bằng BCrypt trước khi lưu vào database
- JWT token cho session management
- Tài khoản root được tạo tự động với mật khẩu ngẫu nhiên mỗi lần khởi động

---

## 🔌 API Endpoints

### Authentication APIs (Public - không cần token)

#### 1. Đăng ký tài khoản mới
**POST** `/api/auth/register`

Đăng ký tài khoản mới. Tài khoản sẽ được tạo với nhóm UNCLASSIFIED và cần xác thực email trước khi đăng nhập.

**Request:**
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "password": "MySecurePass123!",
  "email": "john@example.com"
}
```

**Success Response (200):**
```json
{
  "message": "Registration successful! Please check your email (john@example.com) for verification code to activate your account."
}
```

**Error Response (400):**
```json
{
  "message": "Username already exists"
}
```

---

#### 2. Xác thực tài khoản (POST)
**POST** `/api/auth/verify`

Kích hoạt tài khoản bằng mã xác thực đã gửi qua email.

**Request:**
```http
POST /api/auth/verify
Content-Type: application/json

{
  "username": "johndoe",
  "verifyCode": "ABC123"
}
```

**Success Response (200):**
```json
{
  "message": "Account activated successfully! You can now login with your credentials."
}
```

**Error Response (400):**
```json
{
  "message": "Invalid verification code"
}
```

---

#### 3. Xác thực tài khoản (GET - qua link)
**GET** `/api/auth/verify?username={username}&code={code}`

Alternative method: Xác thực trực tiếp qua link trong email.

**Example:**
```
http://localhost:8080/api/auth/verify?username=johndoe&code=ABC123
```

---

#### 4. Đăng nhập
**POST** `/api/auth/login`

Đăng nhập vào hệ thống. Tài khoản phải đã được kích hoạt.

**Request:**
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "MySecurePass123!"
}
```

**Success Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "johndoe",
  "email": "john@example.com",
  "userGroup": "UNCLASSIFIED"
}
```

**Error Response (400) - Chưa kích hoạt:**
```json
{
  "message": "Account is not activated. Please check your email for verification code."
}
```

**Error Response (400) - Sai thông tin:**
```json
{
  "message": "Invalid username or password"
}
```

---

### Admin APIs (Yêu cầu ADMIN role)

Tất cả các API dưới đây yêu cầu:
- Header: `Authorization: Bearer {JWT_TOKEN}`
- User phải có role ADMIN

#### 5. Lấy danh sách tất cả người dùng
**GET** `/api/admin/users`

**Request:**
```http
GET /api/admin/users
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Success Response (200):**
```json
[
  {
    "id": 1,
    "username": "admin",
    "email": "admin@demo.com",
    "userGroup": "ADMIN",
    "active": true
  },
  {
    "id": 2,
    "username": "johndoe",
    "email": "john@example.com",
    "userGroup": "UNCLASSIFIED",
    "active": true
  }
]
```

---

#### 6. Thêm người dùng mới (Admin)
**POST** `/api/admin/users`

Admin tạo user mới. Hệ thống tự động tạo mật khẩu và gửi email cho user.

**Request:**
```http
POST /api/admin/users
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "username": "newemployee",
  "email": "employee@company.com",
  "userGroup": "SECRET"
}
```

**Success Response (200):**
```json
{
  "message": "User created successfully and email sent with credentials"
}
```

**Note:** User được tạo bởi admin sẽ:
- Tự động active (không cần verify)
- Nhận email với username và password ngẫu nhiên
- Có thể đăng nhập ngay lập tức

---

#### 7. Cập nhật nhóm người dùng
**PUT** `/api/admin/users/{userId}`

Thay đổi nhóm (group) của người dùng.

**Request:**
```http
PUT /api/admin/users/2
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "userGroup": "TOP_SECRET"
}
```

**Success Response (200):**
```json
{
  "message": "User group updated successfully"
}
```

---

#### 8. Xóa người dùng
**DELETE** `/api/admin/users/{userId}`

Xóa vĩnh viễn người dùng khỏi hệ thống.

**Request:**
```http
DELETE /api/admin/users/2
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Success Response (200):**
```json
{
  "message": "User deleted successfully"
}
```

---

## 🗄️ Database Schema

### User Table
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,  -- BCrypt hashed
    email VARCHAR(255) UNIQUE NOT NULL,
    user_group VARCHAR(50) NOT NULL,  -- ADMIN, TOP_SECRET, SECRET, UNCLASSIFIED
    verify_code VARCHAR(10),          -- Verification code for email activation
    active BOOLEAN NOT NULL DEFAULT FALSE,  -- Account activation status
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

---

## ⚙️ Cấu hình

### 1. Application Properties
File: `src/main/resources/application.properties`

```properties
# Database
spring.datasource.url=jdbc:h2:file:./data/demo_db
spring.h2.console.enabled=true

# JWT
jwt.secret=your-secret-key-change-this-in-production-must-be-at-least-256-bits-long
jwt.expiration=86400000

# MailGun
mailgun.api.key=your-mailgun-api-key-here
mailgun.domain=your-mailgun-domain.mailgun.org
mailgun.from.email=noreply@your-mailgun-domain.mailgun.org
```

### 2. MailGun Setup
1. Đăng ký tài khoản tại https://www.mailgun.com/
2. Lấy API Key từ dashboard
3. Thêm và verify domain của bạn
4. Cập nhật `application.properties` với thông tin MailGun

---

## 🚀 Khởi động ứng dụng

### Windows (PowerShell)
```powershell
.\gradlew.bat bootRun
```

### Linux/Mac
```bash
./gradlew bootRun
```

Ứng dụng sẽ chạy tại: http://localhost:8080

---

## 👤 Tài khoản khởi tạo

Khi ứng dụng khởi động, hệ thống tự động tạo các tài khoản sau (đã active):

| Username | Password    | Email            | Group        | Active | Verify Code |
|----------|-------------|------------------|--------------|--------|-------------|
| root     | (random)*   | root@demo.com    | ADMIN        | ✓      | null        |
| admin    | admin123    | admin@demo.com   | ADMIN        | ✓      | null        |
| user1    | password123 | user1@demo.com   | TOP_SECRET   | ✓      | null        |
| user2    | password123 | user2@demo.com   | SECRET       | ✓      | null        |
| user3    | password123 | user3@demo.com   | UNCLASSIFIED | ✓      | null        |

*Mật khẩu root được tạo ngẫu nhiên mỗi lần khởi động và hiển thị trên console.

---

## 🔒 Bảo mật

### Hash Algorithm
- **BCrypt** - Spring Security's default
- Salt tự động
- One-way hashing (không thể decrypt)
- Mỗi lần hash cùng password cho kết quả khác nhau

### JWT Token
- Expiration: 24 giờ (86400000ms)
- Algorithm: HS256
- Secret key cần thay đổi trong production

### Email Verification Flow
1. User đăng ký → Tạo tài khoản (active=false)
2. Hệ thống gửi email với verification code (6 ký tự)
3. User nhập code hoặc click link trong email
4. Account được kích hoạt (active=true)
5. User có thể đăng nhập

---

## 📧 Email Templates

### Registration Email
```
Subject: Please Verify Your Account

Hello {username},

Thank you for registering!

Please use the following verification code to activate your account:

Verification Code: ABC123

Or use this link to verify: 
http://localhost:8080/api/auth/verify?username={username}&code=ABC123

If you did not create this account, please ignore this email.

Best regards,
The Team
```

### Admin Created User Email
```
Subject: Welcome to the System - Your Account Details

Hello {username},

Your account has been created by an administrator.

Your login credentials:
Username: {username}
Password: {random_password}

Your account is already activated and ready to use.
Please change your password after your first login.

Best regards,
Admin Team
```

---

## 🧪 Testing với Postman/cURL

### Example: Full Registration Flow

#### Step 1: Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test123!",
    "email": "test@example.com"
  }'
```

#### Step 2: Verify (check email for code)
```bash
curl -X POST http://localhost:8080/api/auth/verify \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "verifyCode": "ABC123"
  }'
```

#### Step 3: Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test123!"
  }'
```

#### Step 4: Use JWT token for protected endpoints
```bash
curl -X GET http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

---

## 🔍 H2 Console

Truy cập database console tại: http://localhost:8080/h2-console

- **JDBC URL**: `jdbc:h2:file:./data/demo_db`
- **Username**: `sa`
- **Password**: (empty)

---

## 📝 Notes

- Mật khẩu trong database được hash bằng BCrypt, không thể xem plain text
- Verification code có 6 ký tự (alphanumeric)
- JWT token hết hạn sau 24 giờ
- User tự đăng ký mặc định có group UNCLASSIFIED
- User được admin tạo có thể có bất kỳ group nào
- Chỉ admin mới có thể thay đổi group của user
