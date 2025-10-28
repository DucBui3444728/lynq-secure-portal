# Email Verification System - Testing Guide

## 🎯 Overview
Complete email verification flow has been implemented for user registration.

## 📋 Flow Diagram

```
1. User Registration (register.html)
   ↓
2. Backend sends verification code via email
   ↓
3. User redirected to verification page (verify.html)
   ↓
4. User enters 6-digit code from email
   ↓
5. Account activated
   ↓
6. User redirected to login page
```

## 🔧 Components Added

### 1. Frontend Files

#### `verify.html`
- Verification form with username and code fields
- Auto-fills username from URL parameter or localStorage
- Validates 6-digit code format
- Includes resend code link (placeholder)

#### `auth.js` - New Functions
- `verifyAccount(username, verifyCode)` - Verify user account
- Updated `register()` - Redirects to verify page after registration
- Updated `login()` - Redirects to verify page if account not activated

### 2. Backend APIs (Already Implemented)

#### POST `/api/auth/register`
- Creates new user with `active=false`
- Generates 6-digit verification code
- Sends verification email
- Response: `{ message: "Registration successful! Please check your email..." }`

#### POST `/api/auth/verify`
Request:
```json
{
  "username": "alice",
  "verifyCode": "123456"
}
```
Response:
```json
{
  "message": "Account activated successfully! You can now login..."
}
```

#### GET `/api/auth/verify?username=alice&code=123456`
- Alternative verification via URL (for email links)

#### POST `/api/auth/login`
- Checks if user is active before allowing login
- If not active, returns error: "Account is not activated. Please check your email for verification code."

## 🧪 Testing Steps

### Test 1: Complete Registration Flow

1. **Start the application:**
   ```bash
   .\gradlew.bat bootRun
   ```

2. **Open register page:**
   - Navigate to: http://localhost:8080/register.html

3. **Fill registration form:**
   - Username: `testuser`
   - Email: `your-email@example.com`
   - Password: `password123`
   - Confirm Password: `password123`
   - Check "I agree to terms"
   - Click "Sign Up"

4. **Check email:**
   - Check your inbox for verification code (6 digits)
   - You should see email from the configured sender

5. **Verify account:**
   - After registration, you'll be redirected to `verify.html`
   - Username should be pre-filled
   - Enter the 6-digit code from email
   - Click "Verify Account"

6. **Login:**
   - After successful verification, you'll be redirected to login page
   - Login with your credentials

### Test 2: Login Before Verification

1. **Register new account** but don't verify yet

2. **Try to login:**
   - Go to: http://localhost:8080/
   - Enter username and password
   - Click "Login"

3. **Expected result:**
   - Error message: "Account is not activated. Please check your email for verification code."
   - Automatically redirected to verify page after 2 seconds

### Test 3: Invalid Verification Code

1. **Go to verify page** with a pending username

2. **Enter wrong code:**
   - Enter: `000000` (or any wrong code)
   - Click "Verify Account"

3. **Expected result:**
   - Error message: "Verification failed. Please check your code and try again."
   - Form remains, allowing retry

### Test 4: Direct URL Verification (Email Link)

1. **From email**, get the verification link format:
   ```
   http://localhost:8080/verify.html?username=testuser&code=123456
   ```

2. **Or use API directly:**
   ```bash
   curl -X GET "http://localhost:8080/api/auth/verify?username=testuser&code=123456"
   ```

## 📧 Email Configuration

Ensure your `application.properties` has correct mail settings:

```properties
# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

mail.from.email=your-email@gmail.com
mail.from.name=Your App Name
```

## 🔍 Check Database

To verify user status in database:

1. **Access H2 Console:**
   - URL: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:file:./data/demo_db`
   - Username: `sa`
   - Password: (leave empty)

2. **Query users:**
   ```sql
   SELECT username, email, active, verify_code FROM users;
   ```

3. **Expected fields:**
   - `active`: `false` before verification, `true` after
   - `verify_code`: 6-digit code (or null after verification)

## 🎨 UI Features

### Verify Page Features:
- ✅ Auto-filled username from URL or localStorage
- ✅ 6-digit code input with format validation
- ✅ Pattern validation (only numbers)
- ✅ Maxlength constraint (6 characters)
- ✅ Readonly username field
- ✅ Resend code link (placeholder for future)
- ✅ Back to login link
- ✅ Success/error message display
- ✅ Auto-redirect after success

### Register Page Updates:
- ✅ Redirects to verify page after successful registration
- ✅ Stores username in localStorage for verify page
- ✅ Updated success message

### Login Page Updates:
- ✅ Detects unactivated accounts
- ✅ Shows appropriate error message
- ✅ Auto-redirects to verify page if account not activated

## 🚀 Next Steps (Optional Enhancements)

1. **Resend Verification Code:**
   - Add API endpoint: `POST /api/auth/resend-verification`
   - Implement in frontend resend link

2. **Code Expiration:**
   - Add expiry time to verification codes (e.g., 15 minutes)
   - Check expiration in verify endpoint

3. **Rate Limiting:**
   - Limit verification attempts (e.g., 5 tries)
   - Lock account after too many failed attempts

4. **Email Templates:**
   - Use HTML email templates
   - Add company branding
   - Include clickable verification button

## 📱 Demo Users (Pre-created)

These users are already activated (for testing other features):

| Username | Password | Group | Email | Active |
|----------|----------|-------|-------|--------|
| root | (random) | ADMIN | root@demo.com | ✅ |
| charlie | password123 | TOP_SECRET | charlie@demo.com | ✅ |
| alice | password123 | SECRET | alice@demo.com | ✅ |
| bob | password123 | UNCLASSIFIED | bob@demo.com | ✅ |

## 🐛 Troubleshooting

### Issue: Not receiving verification emails

**Solution:**
1. Check Gmail App Password is correct
2. Check spam/junk folder
3. Verify SMTP settings in `application.properties`
4. Check console logs for email sending errors

### Issue: "No username found" on verify page

**Solution:**
1. Clear browser localStorage
2. Register again through register page
3. Don't manually navigate to verify.html

### Issue: Code doesn't match

**Solution:**
1. Check database for actual code: 
   ```sql
   SELECT verify_code FROM users WHERE username='testuser';
   ```
2. Ensure you're entering all 6 digits
3. Code is case-sensitive (numbers only)

## ✅ Success Criteria

- ✅ User can register with email
- ✅ Verification code sent to email
- ✅ User redirected to verify page
- ✅ User can enter code and activate account
- ✅ Login blocked until verification
- ✅ Proper error messages shown
- ✅ Smooth UX with auto-redirects

---

**Created:** October 25, 2025  
**Last Updated:** October 25, 2025  
**Status:** ✅ Fully Implemented
