# Postman Testing Guide for Biba Integrity System

This guide provides step-by-step instructions for testing the Biba Integrity Access Control system using Postman with JWT authentication.

## Prerequisites

1. Start the Spring Boot application:
   ```powershell
   .\gradlew.bat bootRun
   ```
2. Server runs on: `http://localhost:8080`
3. Import this guide or create requests manually in Postman

## Setup Postman Environment

### Create Environment Variables

1. Go to **Environments** in Postman
2. Create new environment: "Biba Local"
3. Add variables:
   - `baseUrl`: `http://localhost:8080`
   - `accessToken`: (leave empty, will be set by tests)
   - `refreshToken`: (leave empty, will be set by tests)

## Demo Users and Passwords

| Username | Password | User Group | Integrity Level |
|----------|----------|-----------|-----------------|
| `root` | (generated at startup) | ADMIN | TOP_SECRET |
| `charlie` | `charlie123` | TOP_SECRET | TOP_SECRET |
| `alice` | `alice123` | SECRET | SECRET |
| `bob` | `bob123` | UNCLASSIFIED | UNCLASSIFIED |

**Note**: Check the server console output on startup to get the root password.

---

## Authentication Flow

### 1. Login to Get Access Token

Before testing any Biba endpoints, you must first login to obtain an access token.

#### Login as Alice (SECRET)

```
POST {{baseUrl}}/auth/login
```

**Headers:**
```
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "username": "alice",
  "password": "alice123"
}
```

**Expected Response:**
- Status: `200 OK`
- Body:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer"
}
```

**Postman Test Script** (add to Tests tab):
```javascript
if (pm.response.code === 200) {
    const response = pm.response.json();
    pm.environment.set("accessToken", response.accessToken);
    pm.environment.set("refreshToken", response.refreshToken);
    console.log("Access token saved to environment");
}
```

---

### 2. Using Access Token

After login, all requests must include the access token in the Authorization header:

```
Authorization: Bearer {{accessToken}}
```

---

## Test Collection

### 0. Authentication Tests

#### 0.1 Login - alice (SUCCESS)

```
POST {{baseUrl}}/auth/login
```

**Headers:**
```
Content-Type: application/json
```

**Body:**
```json
{
  "username": "alice",
  "password": "alice123"
}
```

**Tests Script:**
```javascript
if (pm.response.code === 200) {
    const response = pm.response.json();
    pm.environment.set("accessToken", response.accessToken);
    pm.environment.set("refreshToken", response.refreshToken);
}
```

---

#### 0.2 Login - bob (SUCCESS)

```
POST {{baseUrl}}/auth/login
```

**Body:**
```json
{
  "username": "bob",
  "password": "bob123"
}
```

---

#### 0.3 Login - charlie (SUCCESS)

```
POST {{baseUrl}}/auth/login
```

**Body:**
```json
{
  "username": "charlie",
  "password": "charlie123"
}
```

---

#### 0.4 Login - root (SUCCESS)

```
POST {{baseUrl}}/auth/login
```

**Body:**
```json
{
  "username": "root",
  "password": "<check_server_console_for_password>"
}
```

---

### 1. Admin Endpoints

#### 1.1 Admin Ping (Success - with root token)

**First login as root, then:**

```
GET {{baseUrl}}/api/admin/ping
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
```

**Expected Response:**
- Status: `200 OK`
- Body: `"ok"`

---

#### 1.2 Admin Ping (Denied - with bob token)

**First login as bob, then:**

```
GET {{baseUrl}}/api/admin/ping
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Access Denied"
}
```

---

### 2. Finance Endpoints (TOP_SECRET Level)

**First login as the appropriate user to get access token**

#### 2.1 Audit Expenses - root (Success)

```
GET {{baseUrl}}/api/finances/audit_expenses
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of expenses
```json
[
  {
    "id": 1,
    "by": "root",
    "amount": 1000.50,
    "memo": "Office supplies"
  }
]
```

---

#### 2.2 Add Expense - root (Success)

```
POST {{baseUrl}}/api/finances/add_expense
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "amount": 2500.75,
  "memo": "Monthly software licenses"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created expense
```json
{
  "id": 2,
  "by": "root",
  "amount": 2500.75,
  "memo": "Monthly software licenses"
}
```

---

#### 2.3 Add Expense - alice (Denied - No Write Up)

**First login as alice to get her token**

```
POST {{baseUrl}}/api/finances/add_expense
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "amount": 500.00,
  "memo": "Unauthorized expense"
}
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no write up. Subject level SECRET cannot write to object level TOP_SECRET"
}
```

---

#### 2.4 Audit Expenses - alice (Success - Read Up Allowed)

```
GET {{baseUrl}}/api/finances/audit_expenses
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of expenses

---

#### 2.5 Audit Expenses - bob (Success - Read Up Allowed)

**First login as bob**

```
GET {{baseUrl}}/api/finances/audit_expenses
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of expenses

---

#### 2.6 Add Expense - Invalid Data (Validation Error)

```
POST {{baseUrl}}/api/finances/add_expense
```

**Headers:**
```
Authorization: Bearer {{accessToken}}
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "amount": -100,
  "memo": ""
}
```

**Expected Response:**
- Status: `400 BAD REQUEST`
- Body:
```json
{
  "error": "BAD_REQUEST",
  "fieldErrors": {
    "amount": "Amount must be positive",
    "memo": "Memo is required"
  }
}
```

---

### 3. Timesheet Endpoints (TOP_SECRET Level)

#### 3.1 Audit Timesheets - root (Success)

```
GET {{baseUrl}}/api/timesheet/audit_timesheets
```

**Headers:**
```
X-Demo-User: root
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of timesheet entries

---

#### 3.2 Submit Timesheet - root (Success)

```
POST {{baseUrl}}/api/timesheet/submit_timesheet
```

**Headers:**
```
X-Demo-User: root
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "hours": 8,
  "note": "Backend development work"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created timesheet entry
```json
{
  "id": 1,
  "by": "root",
  "hours": 8,
  "note": "Backend development work"
}
```

---

#### 3.3 Submit Timesheet - bob (Denied - No Write Up)

```
POST {{baseUrl}}/api/timesheet/submit_timesheet
```

**Headers:**
```
X-Demo-User: bob
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "hours": 8,
  "note": "Daily work"
}
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no write up. Subject level UNCLASSIFIED cannot write to object level TOP_SECRET"
}
```

---

#### 3.4 Submit Timesheet - Invalid Data

```
POST {{baseUrl}}/api/timesheet/submit_timesheet
```

**Headers:**
```
X-Demo-User: root
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "hours": 0,
  "note": ""
}
```

**Expected Response:**
- Status: `400 BAD REQUEST`
- Body contains validation errors

---

### 4. Meeting Endpoints (SECRET Level)

#### 4.1 View Meeting Minutes - alice (Success)

```
GET {{baseUrl}}/api/meetings/view_meeting_minutes
```

**Headers:**
```
X-Demo-User: alice
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of meeting minutes

---

#### 4.2 Add Meeting Minutes - alice (Success)

```
POST {{baseUrl}}/api/meetings/add_meeting_minutes
```

**Headers:**
```
X-Demo-User: alice
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "text": "Q4 planning meeting: Discussed budget allocation and project timelines"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created meeting minutes
```json
{
  "id": 1,
  "by": "alice",
  "text": "Q4 planning meeting: Discussed budget allocation and project timelines"
}
```

---

#### 4.3 Add Meeting Minutes - bob (Denied - No Write Up)

```
POST {{baseUrl}}/api/meetings/add_meeting_minutes
```

**Headers:**
```
X-Demo-User: bob
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "text": "Unauthorized meeting notes"
}
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no write up. Subject level UNCLASSIFIED cannot write to object level SECRET"
}
```

---

#### 4.4 View Meeting Minutes - root (Denied - No Read Down)

```
GET {{baseUrl}}/api/meetings/view_meeting_minutes
```

**Headers:**
```
X-Demo-User: root
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no read down. Subject level TOP_SECRET cannot read object level SECRET"
}
```

---

#### 4.5 Add Meeting Minutes - root (Success - Write Down Allowed)

```
POST {{baseUrl}}/api/meetings/add_meeting_minutes
```

**Headers:**
```
X-Demo-User: root
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "text": "Admin override: Critical security update meeting"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created meeting minutes

---

#### 4.6 View Meeting Minutes - bob (Success - Read Up Allowed)

```
GET {{baseUrl}}/api/meetings/view_meeting_minutes
```

**Headers:**
```
X-Demo-User: bob
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of meeting minutes

---

### 5. Roster Endpoints (UNCLASSIFIED Level)

#### 5.1 View Roster - bob (Success)

```
GET {{baseUrl}}/api/roster/view_roster
```

**Headers:**
```
X-Demo-User: bob
```

**Expected Response:**
- Status: `200 OK`
- Body: Array of roster shifts

---

#### 5.2 Add Roster Shift - bob (Success)

```
POST {{baseUrl}}/api/roster/roster_shift
```

**Headers:**
```
X-Demo-User: bob
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "shift": "Monday 9AM-5PM, Main Office"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created roster shift
```json
{
  "id": 1,
  "by": "bob",
  "shift": "Monday 9AM-5PM, Main Office"
}
```

---

#### 5.3 View Roster - root (Denied - No Read Down)

```
GET {{baseUrl}}/api/roster/view_roster
```

**Headers:**
```
X-Demo-User: root
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no read down. Subject level TOP_SECRET cannot read object level UNCLASSIFIED"
}
```

---

#### 5.4 Add Roster Shift - root (Success - Write Down Allowed)

```
POST {{baseUrl}}/api/roster/roster_shift
```

**Headers:**
```
X-Demo-User: root
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "shift": "Tuesday 10AM-6PM, Remote"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created roster shift

---

#### 5.5 View Roster - alice (Denied - No Read Down)

```
GET {{baseUrl}}/api/roster/view_roster
```

**Headers:**
```
X-Demo-User: alice
```

**Expected Response:**
- Status: `403 FORBIDDEN`
- Body:
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no read down. Subject level SECRET cannot read object level UNCLASSIFIED"
}
```

---

#### 5.6 Add Roster Shift - alice (Success - Write Down Allowed)

```
POST {{baseUrl}}/api/roster/roster_shift
```

**Headers:**
```
X-Demo-User: alice
Content-Type: application/json
```

**Body (raw JSON):**
```json
{
  "shift": "Wednesday 8AM-4PM, Branch Office"
}
```

**Expected Response:**
- Status: `200 OK`
- Body: Created roster shift

---

## Quick Test Scenarios

### Scenario 1: ADMIN (root) Full Access Test

**Step 1**: Login as root
```
POST /auth/login
Body: {"username": "root", "password": "<generated>"}
Save accessToken to environment
```

**Step 2**: Test endpoints with root's token
1. ✅ GET `/api/admin/ping` → 200
2. ✅ GET `/api/finances/audit_expenses` → 200
3. ✅ POST `/api/finances/add_expense` → 200
4. ✅ GET `/api/timesheet/audit_timesheets` → 200
5. ✅ POST `/api/timesheet/submit_timesheet` → 200
6. ❌ GET `/api/meetings/view_meeting_minutes` → 403 (no read down)
7. ✅ POST `/api/meetings/add_meeting_minutes` → 200 (write down OK)
8. ❌ GET `/api/roster/view_roster` → 403 (no read down)
9. ✅ POST `/api/roster/roster_shift` → 200 (write down OK)

### Scenario 2: SECRET User (alice) Test

**Step 1**: Login as alice
```
POST /auth/login
Body: {"username": "alice", "password": "alice123"}
Save accessToken to environment
```

**Step 2**: Test endpoints with alice's token
1. ❌ GET `/api/admin/ping` → 403 (not admin)
2. ✅ GET `/api/finances/audit_expenses` → 200 (read up OK)
3. ❌ POST `/api/finances/add_expense` → 403 (no write up)
4. ✅ GET `/api/timesheet/audit_timesheets` → 200 (read up OK)
5. ❌ POST `/api/timesheet/submit_timesheet` → 403 (no write up)
6. ✅ GET `/api/meetings/view_meeting_minutes` → 200
7. ✅ POST `/api/meetings/add_meeting_minutes` → 200
8. ❌ GET `/api/roster/view_roster` → 403 (no read down)
9. ✅ POST `/api/roster/roster_shift` → 200 (write down OK)

### Scenario 3: UNCLASSIFIED User (bob) Test

**Step 1**: Login as bob
```
POST /auth/login
Body: {"username": "bob", "password": "bob123"}
Save accessToken to environment
```

**Step 2**: Test endpoints with bob's token
1. ❌ GET `/api/admin/ping` → 403 (not admin)
2. ✅ GET `/api/finances/audit_expenses` → 200 (read up OK)
3. ❌ POST `/api/finances/add_expense` → 403 (no write up)
4. ✅ GET `/api/timesheet/audit_timesheets` → 200 (read up OK)
5. ❌ POST `/api/timesheet/submit_timesheet` → 403 (no write up)
6. ✅ GET `/api/meetings/view_meeting_minutes` → 200 (read up OK)
7. ❌ POST `/api/meetings/add_meeting_minutes` → 403 (no write up)
8. ✅ GET `/api/roster/view_roster` → 200
9. ✅ POST `/api/roster/roster_shift` → 200

---

## Biba Rules Summary

### Read Rule: No Read Down
- **TOP_SECRET** can only read **TOP_SECRET** ❌ Cannot read SECRET or UNCLASSIFIED
- **SECRET** can read **TOP_SECRET** and **SECRET** ❌ Cannot read UNCLASSIFIED
- **UNCLASSIFIED** can read **all levels** ✅

### Write Rule: No Write Up
- **TOP_SECRET** can write to **all levels** ✅
- **SECRET** can write to **SECRET** and **UNCLASSIFIED** ❌ Cannot write to TOP_SECRET
- **UNCLASSIFIED** can only write to **UNCLASSIFIED** ❌ Cannot write to SECRET or TOP_SECRET

---

## Importing to Postman

### Method 1: Manual Creation
1. Create a new Collection: "Biba Integrity Tests"
2. Add requests one by one using the examples above
3. Set headers for each request

### Method 2: Use Postman Collection Format

Create a file `Biba_Tests.postman_collection.json`:

```json
{
  "info": {
    "name": "Biba Integrity System Tests",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Admin",
      "item": [
        {
          "name": "Admin Ping - root (Success)",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "X-Demo-User",
                "value": "root",
                "type": "text"
              }
            ],
            "url": {
              "raw": "{{baseUrl}}/api/admin/ping",
              "host": ["{{baseUrl}}"],
              "path": ["api", "admin", "ping"]
            }
          }
        },
        {
          "name": "Admin Ping - bob (Denied)",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "X-Demo-User",
                "value": "bob",
                "type": "text"
              }
            ],
            "url": {
              "raw": "{{baseUrl}}/api/admin/ping",
              "host": ["{{baseUrl}}"],
              "path": ["api", "admin", "ping"]
            }
          }
        }
      ]
    },
    {
      "name": "Finances",
      "item": [
        {
          "name": "Audit Expenses - root (Success)",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "X-Demo-User",
                "value": "root",
                "type": "text"
              }
            ],
            "url": {
              "raw": "{{baseUrl}}/api/finances/audit_expenses",
              "host": ["{{baseUrl}}"],
              "path": ["api", "finances", "audit_expenses"]
            }
          }
        },
        {
          "name": "Add Expense - root (Success)",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "X-Demo-User",
                "value": "root",
                "type": "text"
              },
              {
                "key": "Content-Type",
                "value": "application/json",
                "type": "text"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"amount\": 2500.75,\n  \"memo\": \"Monthly software licenses\"\n}"
            },
            "url": {
              "raw": "{{baseUrl}}/api/finances/add_expense",
              "host": ["{{baseUrl}}"],
              "path": ["api", "finances", "add_expense"]
            }
          }
        },
        {
          "name": "Add Expense - alice (Denied)",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "X-Demo-User",
                "value": "alice",
                "type": "text"
              },
              {
                "key": "Content-Type",
                "value": "application/json",
                "type": "text"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"amount\": 500.00,\n  \"memo\": \"Unauthorized expense\"\n}"
            },
            "url": {
              "raw": "{{baseUrl}}/api/finances/add_expense",
              "host": ["{{baseUrl}}"],
              "path": ["api", "finances", "add_expense"]
            }
          }
        }
      ]
    }
  ]
}
```

Then import this JSON file into Postman via:
1. Postman → Import → Upload Files
2. Select the JSON file
3. All requests will be organized in folders

---

## Tips for Testing

1. **Test in Order**: Follow the scenarios sequentially to understand Biba rules
2. **Check Response Bodies**: Verify not just status codes but also error messages
3. **Use Environment Variables**: Switch between users easily by changing `{{demoUser}}`
4. **Save Responses**: Use Postman's "Save Response" to compare expected vs actual
5. **Collection Runner**: Use Postman's Collection Runner to automate all tests
6. **Console Logs**: Enable Postman Console (View → Show Postman Console) to debug

---

## Troubleshooting

### 401 Unauthorized
- **Missing token**: Check if `Authorization` header is present with `Bearer <token>` format
- **Invalid token**: Token may be expired (15 min lifetime), login again to get new token
- **Malformed token**: Verify the token format is correct

### 403 Forbidden with Biba Message
- ✅ **Expected behavior** - Biba rules are working correctly
- Verify the user's integrity level vs resource level
- Check if you're testing the right scenario (read down or write up violation)

### 403 Forbidden without Biba Message
- User lacks ROLE_ADMIN for admin endpoints
- Spring Security is blocking before Biba rules
- Check if user has the correct role assigned

### 400 Bad Request
- Check JSON body format
- Verify all required fields are present
- Check validation constraints (positive numbers, non-blank strings)

### 500 Internal Server Error
- Check application logs
- Verify server is running
- Check for null pointer exceptions
- Ensure database connection is working

### Token Expired
- Access tokens expire after 15 minutes
- Login again to get a fresh token
- Or use refresh token endpoint: `POST /auth/refresh` with `{"refreshToken": "..."}`

### Environment Variable Issues
- Ensure `accessToken` variable is set in Postman environment
- Check the Tests script is running after login to save tokens
- Verify you're using the correct environment (Biba Local)

---

## Next Steps

After completing these tests:
1. Review the [BIBA_README.md](BIBA_README.md) for system architecture
2. Check [BibaGuard.java](src/main/java/com/example/demo/security/BibaGuard.java) for enforcement logic
3. Run unit tests: `.\gradlew.bat test`
4. Implement custom scenarios based on your requirements

---

**Happy Testing! 🚀**
