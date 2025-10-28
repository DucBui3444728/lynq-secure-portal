# Biba Integrity Access Control System

A production-ready Spring Boot implementation of the **Biba Integrity Model** with complete REST API endpoints for four resources at different integrity levels.

## System Overview

### Biba Model Rules

This system enforces two fundamental Biba integrity rules:

1. **No Read Down**: Subjects at higher integrity levels cannot read objects at lower integrity levels
   - Prevents contamination from less trusted data
   - Example: TOP_SECRET user cannot read UNCLASSIFIED data

2. **No Write Up**: Subjects at lower integrity levels cannot write to objects at higher integrity levels
   - Prevents untrusted data from corrupting trusted data
   - Example: UNCLASSIFIED user cannot write to TOP_SECRET objects

### Integrity Levels

The system uses three integrity levels (highest to lowest):

- `TOP_SECRET` (2)
- `SECRET` (1)
- `UNCLASSIFIED` (0)

### Demo Users

For quick testing, use the `X-Demo-User` header with these values:

| Username | User Group | Integrity Level | Description |
|----------|-----------|-----------------|-------------|
| root | ADMIN | TOP_SECRET | Administrator with highest integrity |
| charlie | TOP_SECRET | TOP_SECRET | Top secret clearance user |
| alice | SECRET | SECRET | Secret clearance user |
| bob | UNCLASSIFIED | UNCLASSIFIED | Basic user with no clearance |

**Note**: According to the assignment specification, the ADMIN role also has TOP_SECRET integrity level.

## Resources and Integrity Levels

| Resource | Base Path | Integrity Level | Description |
|----------|-----------|-----------------|-------------|
| Finances | `/api/finances` | TOP_SECRET | Financial expense records |
| Timesheet | `/api/timesheet` | TOP_SECRET | Employee timesheet entries |
| Meetings | `/api/meetings` | SECRET | Meeting minutes |
| Roster | `/api/roster` | UNCLASSIFIED | Employee roster shifts |

## API Endpoints

### Finance Endpoints (TOP_SECRET)

```
GET  /api/finances/audit_expenses
POST /api/finances/add_expense
```

### Timesheet Endpoints (TOP_SECRET)

```
GET  /api/timesheet/audit_timesheets
POST /api/timesheet/submit_timesheet
```

### Meeting Endpoints (SECRET)

```
GET  /api/meetings/view_meeting_minutes
POST /api/meetings/add_meeting_minutes
```

### Roster Endpoints (UNCLASSIFIED)

```
GET  /api/roster/view_roster
POST /api/roster/roster_shift
```

### Admin Endpoints (ROLE_ADMIN required)

```
GET /api/admin/ping
```

## Getting Started

### Prerequisites

- Java 21
- Gradle 8.x

### Running the Application

```bash
./gradlew bootRun
```

Or on Windows:

```powershell
.\gradlew.bat bootRun
```

The server will start on `http://localhost:8080`

### Building

```bash
./gradlew build
```

## Usage Examples

### Authentication Flow

Before accessing Biba-protected endpoints, you must obtain an access token by logging in:

#### Step 1: Login to Get Access Token

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "alice123"
  }'
```

**Response**:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer"
}
```

#### Step 2: Use Access Token in Authorization Header

All API requests require the `Authorization` header with the Bearer token:

```bash
curl -X GET http://localhost:8080/api/<endpoint> \
  -H "Authorization: Bearer <accessToken>" \
  -H "Content-Type: application/json"
```

### Example 1: root (ADMIN/TOP_SECRET) Access

**Login as root**:
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "root",
    "password": "<generated_password>"
  }'
```

✅ **SUCCESS - Read TOP_SECRET finances**:
```bash
curl -X GET http://localhost:8080/api/finances/audit_expenses \
  -H "Authorization: Bearer <root_access_token>"
```
**Response**: `200 OK` with list of expenses

✅ **SUCCESS - Write to TOP_SECRET finances**:
```bash
curl -X POST http://localhost:8080/api/finances/add_expense \
  -H "Authorization: Bearer <root_access_token>" \
  -H "Content-Type: application/json" \
  -d '{"amount": 1000.50, "memo": "Office supplies"}'
```
**Response**: `200 OK` with created expense

❌ **DENIED - No read down (TOP_SECRET cannot read UNCLASSIFIED)**:
```bash
curl -X GET http://localhost:8080/api/roster/view_roster \
  -H "Authorization: Bearer <root_access_token>"
```
**Response**: `403 FORBIDDEN`
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no read down. Subject level TOP_SECRET cannot read object level UNCLASSIFIED"
}
```

### Example 2: alice (SECRET) Access

**Login as alice**:
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "alice123"
  }'
```

✅ **SUCCESS - Read SECRET meetings**:
```bash
curl -X GET http://localhost:8080/api/meetings/view_meeting_minutes \
  -H "Authorization: Bearer <alice_access_token>"
```
**Response**: `200 OK` with list of meeting minutes

✅ **SUCCESS - Write to SECRET meetings**:
```bash
curl -X POST http://localhost:8080/api/meetings/add_meeting_minutes \
  -H "Authorization: Bearer <alice_access_token>" \
  -H "Content-Type: application/json" \
  -d '{"text": "Q4 planning meeting notes"}'
```
**Response**: `200 OK` with created meeting minutes

❌ **DENIED - No write up (SECRET cannot write to TOP_SECRET)**:
```bash
curl -X POST http://localhost:8080/api/finances/add_expense \
  -H "Authorization: Bearer <alice_access_token>" \
  -H "Content-Type: application/json" \
  -d '{"amount": 500, "memo": "Unauthorized expense"}'
```
**Response**: `403 FORBIDDEN`
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no write up. Subject level SECRET cannot write to object level TOP_SECRET"
}
```

✅ **SUCCESS - Read higher level (SECRET can read TOP_SECRET)**:
```bash
curl -X GET http://localhost:8080/api/finances/audit_expenses \
  -H "Authorization: Bearer <alice_access_token>"
```
**Response**: `200 OK` with list of expenses

### Example 3: bob (UNCLASSIFIED) Access

**Login as bob**:
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "bob",
    "password": "bob123"
  }'
```

✅ **SUCCESS - Read/Write UNCLASSIFIED roster**:
```bash
# Read
curl -X GET http://localhost:8080/api/roster/view_roster \
  -H "Authorization: Bearer <bob_access_token>"

# Write
curl -X POST http://localhost:8080/api/roster/roster_shift \
  -H "Authorization: Bearer <bob_access_token>" \
  -H "Content-Type: application/json" \
  -d '{"shift": "Monday 9AM-5PM"}'
```
**Response**: `200 OK`

❌ **DENIED - No write up (UNCLASSIFIED cannot write to TOP_SECRET)**:
```bash
curl -X POST http://localhost:8080/api/timesheet/submit_timesheet \
  -H "Authorization: Bearer <bob_access_token>" \
  -H "Content-Type: application/json" \
  -d '{"hours": 8, "note": "Daily work"}'
```
**Response**: `403 FORBIDDEN`
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no write up. Subject level UNCLASSIFIED cannot write to object level TOP_SECRET"
}
```

✅ **SUCCESS - Read higher levels (UNCLASSIFIED can read everything)**:
```bash
curl -X GET http://localhost:8080/api/meetings/view_meeting_minutes \
  -H "Authorization: Bearer <bob_access_token>"

curl -X GET http://localhost:8080/api/finances/audit_expenses \
  -H "Authorization: Bearer <bob_access_token>"
```
**Response**: `200 OK`

### Admin Endpoint Example

```bash
curl -X GET http://localhost:8080/api/admin/ping \
  -H "Authorization: Bearer <root_access_token>"
```
**Response**: `200 OK` with body `"ok"`

Non-admin users will receive `403 FORBIDDEN`.

## Request/Response Formats

### Add Expense Request
```json
{
  "amount": 1000.50,
  "memo": "Purchase description"
}
```

### Submit Timesheet Request
```json
{
  "hours": 8,
  "note": "Work description"
}
```

### Add Meeting Minutes Request
```json
{
  "text": "Meeting content"
}
```

### Roster Shift Request
```json
{
  "shift": "Monday 9AM-5PM"
}
```

### Error Response Format
```json
{
  "error": "FORBIDDEN",
  "message": "Biba violation: no write up. Subject level SECRET cannot write to object level TOP_SECRET"
}
```

### Validation Error Response
```json
{
  "error": "BAD_REQUEST",
  "fieldErrors": {
    "amount": "Amount must be positive",
    "memo": "Memo is required"
  }
}
```

## Access Control Matrix

| User | Level | Finances (TS) | Timesheet (TS) | Meetings (S) | Roster (U) |
|------|-------|---------------|----------------|--------------|------------|
| **root (ADMIN)** | TOP_SECRET | Read: ✅ Write: ✅ | Read: ✅ Write: ✅ | Read: ❌ Write: ✅ | Read: ❌ Write: ✅ |
| **charlie** | TOP_SECRET | Read: ✅ Write: ✅ | Read: ✅ Write: ✅ | Read: ❌ Write: ✅ | Read: ❌ Write: ✅ |
| **alice** | SECRET | Read: ✅ Write: ❌ | Read: ✅ Write: ❌ | Read: ✅ Write: ✅ | Read: ❌ Write: ✅ |
| **bob** | UNCLASSIFIED | Read: ✅ Write: ❌ | Read: ✅ Write: ❌ | Read: ✅ Write: ❌ | Read: ✅ Write: ✅ |

Legend:
- ✅ = Allowed
- ❌ = Denied (403 Forbidden)
- TS = TOP_SECRET, S = SECRET, U = UNCLASSIFIED

## Architecture

### Package Structure

```
com.example.demo/
├── config/
│   ├── SecurityConfig.java          # Spring Security configuration
│   └── GlobalExceptionHandler.java  # REST exception handling
├── controller/
│   ├── FinanceController.java       # Finance endpoints
│   ├── TimesheetController.java     # Timesheet endpoints
│   ├── MeetingController.java       # Meeting endpoints
│   ├── RosterController.java        # Roster endpoints
│   └── AdminController.java         # Admin endpoints
├── dto/
│   ├── AddExpenseRequest.java
│   ├── SubmitTimesheetRequest.java
│   ├── AddMeetingMinutesRequest.java
│   └── RosterShiftRequest.java
├── model/
│   ├── IntegrityLevel.java          # Biba integrity levels enum
│   └── UserPrincipal.java           # User identity record
├── security/
│   ├── BibaGuard.java               # Core Biba enforcement logic
│   ├── JwtIntegrityFilter.java      # Request filter for user identity
│   ├── JwtIntegrityResolver.java    # Demo user resolver
│   └── SecurityUtil.java            # Thread-local security context
└── store/
    ├── Expense.java                 # Finance POJO
    ├── ExpenseRepository.java
    ├── TimesheetEntry.java          # Timesheet POJO
    ├── TimesheetRepository.java
    ├── MeetingMinutes.java          # Meeting POJO
    ├── MeetingRepository.java
    ├── RosterShift.java             # Roster POJO
    └── RosterRepository.java
```

### Security Flow

1. **Login** - User authenticates with username/password at `/auth/login`
2. **Token Issued** - Server returns access token (JWT) and refresh token
3. **Request arrives** with `Authorization: Bearer <accessToken>` header
4. **JwtIntegrityFilter** validates JWT and extracts username
5. **Database Lookup** - Queries User table to get UserGroup and integrity level
6. **SecurityContext Setup** - Sets:
   - UserPrincipal in SecurityContext
   - IntegrityLevel in ThreadLocal
   - Spring Security authorities (ROLE_ADMIN or ROLE_USER)
7. **Spring Security** checks role-based authorization (@PreAuthorize)
8. **Controller** creates BibaGuard and enforces read/write rules
9. **BibaGuard** compares subject and object integrity levels
10. **Success**: Returns data (200 OK)
11. **Failure**: GlobalExceptionHandler returns 403 with error details
12. **Token Refresh** - When access token expires, use refresh token to get new access token

### Biba Enforcement Logic

```java
// No read down: subject level must be <= object level
public void enforceRead(IntegrityLevel objectLevel) {
    if (!subjectLevel.isLowerOrEqualTo(objectLevel)) {
        throw new AccessDeniedException("Biba violation: no read down");
    }
}

// No write up: subject level must be >= object level
public void enforceWrite(IntegrityLevel objectLevel) {
    if (!subjectLevel.isHigherOrEqualTo(objectLevel)) {
        throw new AccessDeniedException("Biba violation: no write up");
    }
}
```

## Testing

### Run Unit Tests

```bash
./gradlew test
```

The test suite includes comprehensive tests for:
- Read down violations
- Write up violations
- Allowed read operations
- Allowed write operations
- Admin integrity level behavior

### Manual Testing Checklist

- [ ] root can read/write TOP_SECRET resources
- [ ] root cannot read UNCLASSIFIED resources (read down)
- [ ] alice can read TOP_SECRET resources
- [ ] alice can read/write SECRET resources
- [ ] alice cannot write to TOP_SECRET resources (write up)
- [ ] bob can read all resources
- [ ] bob cannot write to TOP_SECRET or SECRET resources (write up)
- [ ] bob can write to UNCLASSIFIED resources
- [ ] Only root can access /api/admin/ping

## Security Considerations

### For Production Use

1. **Replace Demo Header**: Replace `X-Demo-User` header with real JWT token authentication
2. **Database Storage**: Replace in-memory stores with persistent database (JPA)
3. **Audit Logging**: Add comprehensive audit trail for all access attempts
4. **Rate Limiting**: Implement rate limiting on API endpoints
5. **HTTPS Only**: Enforce HTTPS in production
6. **Token Expiration**: Implement token refresh mechanism
7. **Input Sanitization**: Add additional input validation and sanitization

### Current Implementation

- Uses thread-safe `CopyOnWriteArrayList` for in-memory storage
- ThreadLocal for per-request integrity level isolation
- Stateless session management
- Validation using Jakarta Bean Validation
- Comprehensive exception handling

## Technologies

- **Spring Boot 3.x**: Core framework
- **Java 21**: Programming language
- **Spring Security**: Authentication and authorization
- **Gradle**: Build tool
- **JUnit 5**: Unit testing
- **Lombok**: Boilerplate reduction

## License

This is an educational implementation for demonstrating the Biba Integrity Model.

## References

- [Biba Integrity Model (Wikipedia)](https://en.wikipedia.org/wiki/Biba_Model)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- K. J. Biba, "Integrity Considerations for Secure Computer Systems," MTR-3153, The Mitre Corporation, 1977
