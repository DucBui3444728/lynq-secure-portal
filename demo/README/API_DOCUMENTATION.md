# Spring Boot Authentication & Authorization System

Hệ thống quản lý người dùng với chức năng đăng nhập, đăng ký và phân quyền sử dụng Spring Boot, H2 Database, và JWT.

## Tính năng

### 1. Xác thực (Authentication)
- **Đăng ký (Register)**: Người dùng có thể tự đăng ký tài khoản
- **Đăng nhập (Login)**: Xác thực bằng username và password, trả về JWT token

### 2. Phân quyền (Authorization)
Hệ thống hỗ trợ 4 nhóm người dùng:
- **ADMIN**: Quản trị viên
- **TOP_SECRET**: Bí mật tuyệt đối
- **SECRET**: Bí mật
- **UNCLASSIFIED**: Không phân loại

### 3. Admin Console (Chỉ dành cho ADMIN)
#### 3.1 Add User - Thêm người dùng
- Admin nhập username, email, và group
- Hệ thống tự động tạo mật khẩu ngẫu nhiên
- Gửi email với thông tin đăng nhập đến người dùng

#### 3.2 Modify User - Chỉnh sửa người dùng
- Thay đổi nhóm (group) của người dùng

#### 3.3 Delete User - Xóa người dùng
- Xóa người dùng khỏi hệ thống

## Công nghệ sử dụng
- Spring Boot 3.5.6
- Spring Security với JWT
- Spring Data JPA
- H2 Database (in-memory)
- Lombok
- Jakarta Validation

## Cấu hình Database
- Database: H2 (in-memory)
- URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (empty)
- H2 Console: http://localhost:8080/h2-console

## Khởi động ứng dụng

### Windows (PowerShell)
```powershell
.\gradlew.bat bootRun
```

### Linux/Mac
```bash
./gradlew bootRun
```

## Dữ liệu khởi tạo

Khi ứng dụng khởi động, hệ thống tự động tạo các tài khoản sau:

| Username | Password    | Email            | Group        |
|----------|-------------|------------------|--------------|
| admin    | admin123    | admin@demo.com   | ADMIN        |
| user1    | password123 | user1@demo.com   | TOP_SECRET   |
| user2    | password123 | user2@demo.com   | SECRET       |
| user3    | password123 | user3@demo.com   | UNCLASSIFIED |

## API Endpoints

### Authentication APIs (Public)

#### 1. Đăng nhập
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "email": "admin@demo.com",
  "userGroup": "ADMIN"
}
```

#### 2. Đăng ký
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "email": "newuser@demo.com",
  "userGroup": "UNCLASSIFIED"
}
```

### Admin APIs (Requires ADMIN role)

**Lưu ý**: Tất cả các API admin yêu cầu JWT token trong header:
```
Authorization: Bearer <your-jwt-token>
```

#### 1. Lấy danh sách tất cả người dùng
```http
GET /api/admin/users
Authorization: Bearer <token>
```

#### 2. Lấy thông tin một người dùng
```http
GET /api/admin/users/{userId}
Authorization: Bearer <token>
```

#### 3. Thêm người dùng mới
```http
POST /api/admin/users
Authorization: Bearer <token>
Content-Type: application/json

{
  "username": "newuser2",
  "email": "newuser2@demo.com",
  "userGroup": "SECRET"
}
```

**Response:**
```json
{
  "message": "User created successfully. Credentials have been sent to newuser2@demo.com"
}
```

#### 4. Chỉnh sửa nhóm người dùng
```http
PUT /api/admin/users/{userId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "userGroup": "TOP_SECRET"
}
```

#### 5. Xóa người dùng
```http
DELETE /api/admin/users/{userId}
Authorization: Bearer <token>
```

## Ví dụ sử dụng với cURL

### 1. Đăng nhập
```powershell
curl -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"admin\",\"password\":\"admin123\"}'
```

### 2. Lấy danh sách người dùng (cần token)
```powershell
curl -X GET http://localhost:8080/api/admin/users `
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### 3. Thêm người dùng mới
```powershell
curl -X POST http://localhost:8080/api/admin/users `
  -H "Authorization: Bearer YOUR_TOKEN_HERE" `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"testuser\",\"email\":\"test@demo.com\",\"userGroup\":\"SECRET\"}'
```

## Cấu hình Email

Ứng dụng sử dụng mail server local (localhost:1025) để gửi email. Để test chức năng gửi email:

### Cài đặt MailDev (Optional)
```powershell
npm install -g maildev
maildev
```

Truy cập http://localhost:1080 để xem các email đã gửi.

## Bảo mật

- Mật khẩu được mã hóa bằng BCrypt
- JWT token có thời hạn 24 giờ (configurable)
- CSRF protection tắt cho REST API
- Session management: STATELESS

## Lưu ý

1. H2 database là in-memory, dữ liệu sẽ mất khi restart ứng dụng
2. Để sử dụng persistent database, thay đổi cấu hình trong `application.properties`
3. Secret key trong JWT nên được thay đổi trong môi trường production
4. Mail server configuration cần được cập nhật cho môi trường production

## Troubleshooting

### Lỗi compile
```powershell
.\gradlew.bat clean build
```

### Xem log chi tiết
Thêm vào `application.properties`:
```properties
logging.level.com.example.demo=DEBUG
logging.level.org.springframework.security=DEBUG
```

## License
MIT License
