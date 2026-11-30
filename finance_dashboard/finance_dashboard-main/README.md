# Finance Dashboard — Backend

A production-structured Spring Boot REST API for a finance dashboard system.
Supports role-based access control, financial record management, and aggregated analytics.

---

## 🚀 Live Deployment

| Resource | URL |
|----------|-----|
| **Swagger UI (Interactive Docs)** | https://financedashboard-production-78c0.up.railway.app/api/swagger-ui/index.html |
| **Base API URL** | `https://financedashboard-production-78c0.up.railway.app/api` |
| **Platform** | Railway |

### Quick Start — Try it live

**Step 1 — Register a new account:**
```
POST https://financedashboard-production-78c0.up.railway.app/api/auth/signup
```
```json
{
  "name":     "Your Name",
  "email":    "you@example.com",
  "password": "SecurePass1!"
}
```

**Step 2 — Or log in as the seeded Admin:**
```
POST https://financedashboard-production-78c0.up.railway.app/api/auth/login
```
```json
{
  "email":    "admin@finance.com",
  "password": "Admin@123"
}
```

**Step 3 — Copy the `accessToken`, open Swagger UI, click Authorize, and paste it.**

> **Note:** The database is shared — records you create are visible to all users hitting the live API.

---

## Table of Contents

1. [Tech Stack](#tech-stack)
2. [Project Structure](#project-structure)
3. [Package & File Explanation](#package--file-explanation)
4. [Architecture Decisions](#architecture-decisions)
5. [Role & Access Control Matrix](#role--access-control-matrix)
6. [Running the Application](#running-the-application)
7. [API Reference](#api-reference)
8. [Database Schema](#database-schema)
9. [Configuration Reference](#configuration-reference)
10. [Running Tests](#running-tests)
11. [Assumptions & Tradeoffs](#assumptions--tradeoffs)

---

## Tech Stack

| Layer          | Technology                          |
|----------------|-------------------------------------|
| Language       | Java 17                             |
| Framework      | Spring Boot 3.2                     |
| Security       | Spring Security + JWT (jjwt 0.11)   |
| Persistence    | Spring Data JPA + Hibernate         |
| Database       | PostgreSQL 15                       |
| Migrations     | Flyway                              |
| Validation     | Jakarta Bean Validation             |
| API Docs       | SpringDoc OpenAPI 2 (Swagger UI)    |
| Build          | Maven 3.9                           |
| Containerise   | Docker + Docker Compose             |
| Deployment     | Railway                             |
| Testing        | JUnit 5 + Mockito + MockMvc         |
| Boilerplate    | Lombok                              |

---

## Project Structure

```
finance-dashboard/
├── Dockerfile                          # Multi-stage Docker build
├── docker-compose.yml                  # Full local stack (app + postgres + pgadmin)
├── .dockerignore
├── .env.example                        # Environment variable template
├── pom.xml                             # Maven dependencies
│
├── src/
│   ├── main/
│   │   ├── java/com/finance/dashboard/
│   │   │   ├── FinanceDashboardApplication.java   # Entry point
│   │   │   │
│   │   │   ├── config/                            # Spring configuration beans
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── JpaConfig.java
│   │   │   │   └── OpenApiConfig.java
│   │   │   │
│   │   │   ├── controller/                        # REST endpoints
│   │   │   │   ├── AuthController.java            # signup + login
│   │   │   │   ├── UserController.java
│   │   │   │   ├── FinancialRecordController.java
│   │   │   │   ├── DashboardController.java
│   │   │   │   └── CategoryController.java
│   │   │   │
│   │   │   ├── service/                           # Business logic interfaces
│   │   │   │   ├── AuthService.java               # signup + login contract
│   │   │   │   ├── UserService.java
│   │   │   │   ├── FinancialRecordService.java
│   │   │   │   ├── DashboardService.java
│   │   │   │   ├── CategoryService.java
│   │   │   │   └── impl/                          # Concrete implementations
│   │   │   │       ├── AuthServiceImpl.java
│   │   │   │       ├── UserServiceImpl.java
│   │   │   │       ├── FinancialRecordServiceImpl.java
│   │   │   │       ├── DashboardServiceImpl.java
│   │   │   │       └── CategoryServiceImpl.java
│   │   │   │
│   │   │   ├── repository/                        # Data access layer
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   ├── FinancialRecordRepository.java
│   │   │   │   └── FinancialRecordSpecification.java
│   │   │   │
│   │   │   ├── entity/                            # JPA entities (DB tables)
│   │   │   │   ├── User.java
│   │   │   │   ├── Category.java
│   │   │   │   └── FinancialRecord.java
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── request/                       # Inbound payloads
│   │   │   │   │   ├── SignupRequest.java          # self-registration
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── CreateUserRequest.java
│   │   │   │   │   ├── UpdateUserRequest.java
│   │   │   │   │   ├── CreateFinancialRecordRequest.java
│   │   │   │   │   ├── UpdateFinancialRecordRequest.java
│   │   │   │   │   ├── CreateCategoryRequest.java
│   │   │   │   │   └── RecordFilterRequest.java
│   │   │   │   └── response/                      # Outbound payloads
│   │   │   │       ├── ApiResponse.java
│   │   │   │       ├── PageResponse.java
│   │   │   │       ├── AuthResponse.java
│   │   │   │       ├── UserResponse.java
│   │   │   │       ├── FinancialRecordResponse.java
│   │   │   │       ├── CategoryResponse.java
│   │   │   │       └── DashboardSummaryResponse.java
│   │   │   │
│   │   │   ├── enums/
│   │   │   │   ├── Role.java
│   │   │   │   ├── UserStatus.java
│   │   │   │   └── TransactionType.java
│   │   │   │
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   └── BadRequestException.java
│   │   │   │
│   │   │   ├── security/
│   │   │   │   ├── JwtUtils.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   │
│   │   │   └── util/
│   │   │       └── SecurityUtils.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-test.yml
│   │       └── db/migration/
│   │           └── V1__initial_schema.sql
│   │
│   └── test/
│       └── java/com/finance/dashboard/
│           ├── service/
│           │   ├── UserServiceTest.java
│           │   └── FinancialRecordServiceTest.java
│           └── controller/
│               └── AuthControllerTest.java
```

---

## Package & File Explanation

### `config/`
| File | Purpose |
|------|---------|
| `SecurityConfig.java` | Configures Spring Security: stateless JWT sessions, CSRF disabled, `/auth/**` is public, BCrypt password encoder, exposes `AuthenticationManager` bean |
| `JpaConfig.java` | Enables JPA Auditing so `@CreatedDate` / `@LastModifiedDate` fields auto-populate |
| `OpenApiConfig.java` | Sets up Swagger UI with Bearer token auth support |

### `controller/`
Thin layer — validates input, delegates to service, returns `ApiResponse<T>`. No business logic here.

| File | Endpoints | Roles Allowed |
|------|-----------|---------------|
| `AuthController` | `POST /auth/signup`, `POST /auth/login` | Public |
| `UserController` | `GET/POST/PUT /users`, deactivate/activate | ADMIN |
| `FinancialRecordController` | `GET/POST/PUT/DELETE /records` | GET: all; write: ADMIN |
| `DashboardController` | `GET /dashboard/summary` | ANALYST, ADMIN |
| `CategoryController` | `GET /categories`, `POST /categories` | GET: all; POST: ADMIN |

### `service/` and `service/impl/`
All business logic lives here. Interfaces decouple the controller from implementation details.

| Implementation | Key Responsibility |
|----------------|--------------------|
| `AuthServiceImpl` | Handles signup (register + issue token) and login (verify credentials + issue token) |
| `UserServiceImpl` | CRUD + role/status management; prevents self-deactivation |
| `FinancialRecordServiceImpl` | Full CRUD with soft-delete; composable JPA Specification filtering |
| `DashboardServiceImpl` | Aggregates KPIs from DB queries; builds continuous monthly trend list |
| `CategoryServiceImpl` | Simple CRUD for record categories |

### `repository/`
| File | Purpose |
|------|---------|
| `UserRepository` | Derived query methods for email lookup, role/status filtering |
| `CategoryRepository` | Case-insensitive name lookup and existence check |
| `FinancialRecordRepository` | Custom JPQL for `SUM` aggregations, trend queries, soft-delete filtering; extends `JpaSpecificationExecutor` for dynamic filtering |
| `FinancialRecordSpecification` | Composable predicate builders (type, category, date range, keyword) used with `Specification.where().and()` chains |

### `entity/`
JPA entities mapped to PostgreSQL tables. All use `@EntityListeners(AuditingEntityListener.class)` for automatic timestamp management.

| Entity | Table | Notable Design |
|--------|-------|----------------|
| `User` | `users` | BCrypt password never exposed in responses |
| `Category` | `categories` | Pre-seeded with 10 categories via Flyway |
| `FinancialRecord` | `financial_records` | `deleted` boolean for soft-delete; `createdBy`/`updatedBy` for full audit trail; `BigDecimal` for precision |

### `dto/`
- **`request/`** — validated inbound payloads. `SignupRequest` uses `@Pattern` for password strength. Other annotations like `@NotBlank`, `@DecimalMin`, `@PastOrPresent` enforce rules before code runs.
- **`response/`** — outbound shapes. `ApiResponse<T>` wraps every response uniformly. `PageResponse<T>` wraps `Page<T>` for paginated results.

### `enums/`
| Enum | Values |
|------|--------|
| `Role` | `VIEWER`, `ANALYST`, `ADMIN` |
| `UserStatus` | `ACTIVE`, `INACTIVE` |
| `TransactionType` | `INCOME`, `EXPENSE` |

### `exception/`
| File | Purpose |
|------|---------|
| `GlobalExceptionHandler` | `@RestControllerAdvice` — maps 14 exception types to the correct HTTP status and `ErrorResponse` body |
| `ErrorResponse` | Structured error payload with `status`, `error`, `message`, `path`, `fieldErrors` |
| `ResourceNotFoundException` | 404 — entity not found |
| `DuplicateResourceException` | 409 — uniqueness violation |
| `BadRequestException` | 400 — business rule violation |

### `security/`
| File | Purpose |
|------|---------|
| `JwtUtils` | Generates, parses, and validates JWT tokens; embeds `id` and `role` as custom claims |
| `JwtAuthenticationFilter` | `OncePerRequestFilter` — extracts Bearer token, validates it, loads `UserDetails`, sets `SecurityContext` |
| `CustomUserDetailsService` | Bridges `User` entity with Spring Security; maps `Role` to `ROLE_ADMIN` authority; blocks `INACTIVE` users |

### `util/`
| File | Purpose |
|------|---------|
| `SecurityUtils` | Extracts the full `User` entity or just the `id` from the `SecurityContext` — used in controllers to identify the currently logged-in user |

---

## Architecture Decisions

### 1. JWT stateless authentication
No server-side sessions. Each request carries a self-contained signed token. This makes horizontal scaling trivial — any instance can validate any token.

### 2. Signup issues a token immediately
After registration the user receives a JWT in the same response. This eliminates the need for a second `POST /auth/login` call right after signup, improving the developer and user experience.

### 3. Self-registered users always get VIEWER role
The role is hardcoded to `VIEWER` in `AuthServiceImpl.signup()`. The client cannot request a higher role in the signup body. This prevents privilege escalation. An Admin must explicitly upgrade the role via `PUT /users/{id}`.

### 4. Separation of interfaces and implementations
Every service has an interface in `service/` and an implementation in `service/impl/`. This enables dependency injection by contract, easier mocking in tests, and future swap-out of implementations.

### 5. Soft delete on financial records
Records are never physically deleted. The `deleted = true` flag hides them from all queries. This preserves the audit trail, which is essential for financial data compliance.

### 6. JPA Specifications for dynamic filtering
Instead of writing one JPQL query per filter combination, composable `Specification` predicates are combined at runtime. This cleanly supports all filter permutations with a single repository method.

### 7. `BigDecimal` for monetary amounts
`float`/`double` cannot represent all decimal fractions exactly. Financial calculations use `BigDecimal` with scale 2 — stored as `NUMERIC(15,2)` in PostgreSQL.

### 8. Flyway for schema migrations
All DDL is versioned in `db/migration/`. The schema is never auto-generated by Hibernate in non-development modes (`ddl-auto: validate`). This ensures DB and code stay in sync across deployments.

### 9. Generic `ApiResponse<T>` envelope
Every endpoint returns the same JSON shape. The frontend can always read `success`, `message`, and `data` without special-casing each endpoint.

---

## Role & Access Control Matrix

| Endpoint | VIEWER | ANALYST | ADMIN |
|----------|:------:|:-------:|:-----:|
| `POST /auth/signup` | ✅ | ✅ | ✅ |
| `POST /auth/login` | ✅ | ✅ | ✅ |
| `GET /records` | ✅ | ✅ | ✅ |
| `GET /records/{id}` | ✅ | ✅ | ✅ |
| `POST /records` | ❌ | ❌ | ✅ |
| `PUT /records/{id}` | ❌ | ❌ | ✅ |
| `DELETE /records/{id}` | ❌ | ❌ | ✅ |
| `GET /dashboard/summary` | ❌ | ✅ | ✅ |
| `GET /categories` | ✅ | ✅ | ✅ |
| `POST /categories` | ❌ | ❌ | ✅ |
| `GET /users` | ❌ | ❌ | ✅ |
| `POST /users` | ❌ | ❌ | ✅ |
| `PUT /users/{id}` | ❌ | ❌ | ✅ |
| `POST /users/{id}/deactivate` | ❌ | ❌ | ✅ |
| `POST /users/{id}/activate` | ❌ | ❌ | ✅ |

---

## Running the Application

### Prerequisites
- Docker Desktop 4+ (includes Compose v2)
- Ports 8080 and 5432 free on your machine

### Option A — Docker Compose (recommended)

```bash
# 1. Clone the repository
git clone https://github.com/your-org/finance-dashboard.git
cd finance-dashboard

# 2. Start the full stack (PostgreSQL + Spring Boot app)
docker compose up -d

# 3. Watch the logs
docker compose logs -f app

# 4. App is ready when you see:
#    Started FinanceDashboardApplication in X.XXX seconds
```

**With pgAdmin (database GUI):**
```bash
docker compose --profile tools up -d
# Access pgAdmin at http://localhost:5050
# Email: admin@finance.com | Password: admin
```

**Stop everything:**
```bash
docker compose down       # keep data volume
docker compose down -v    # also wipe the DB
```

### Option B — Local development (Maven + local Postgres)

```bash
cp .env.example .env
export $(cat .env | xargs)
./mvnw spring-boot:run
```

---

## API Reference

### Base URL

| Environment | Base URL |
|-------------|----------|
| **Production (live)** | `https://financedashboard-production-78c0.up.railway.app/api` |
| **Local** | `http://localhost:8080/api` |

### Interactive Docs (Swagger UI)

| Environment | URL |
|-------------|-----|
| **Production** | https://financedashboard-production-78c0.up.railway.app/api/swagger-ui/index.html |
| **Local** | http://localhost:8080/api/swagger-ui/index.html |

---

### Authentication — Public Endpoints

Both endpoints require no token and return a JWT on success.

---

#### `POST /auth/signup` — Register a new account

Self-registration. The account is always created with the **VIEWER** role.
A JWT is returned immediately — no second login call needed.

**Request body:**
```json
{
  "name":     "Jane Doe",
  "email":    "jane@example.com",
  "password": "SecurePass1!"
}
```

**Password rules:** min 8 chars, must include uppercase, lowercase, digit, and special character (`@$!%*?&`).

**Response 201 Created:**
```json
{
  "success": true,
  "message": "Account created successfully",
  "data": {
    "accessToken": "eyJhbGci...",
    "tokenType":   "Bearer",
    "userId":      5,
    "name":        "Jane Doe",
    "email":       "jane@example.com",
    "role":        "VIEWER"
  }
}
```

| Status | Reason |
|--------|--------|
| 400 | Missing field, invalid email, or password too weak |
| 409 | Email already registered |

---

#### `POST /auth/login` — Log in

**Request body:**
```json
{
  "email":    "admin@finance.com",
  "password": "Admin@123"
}
```

**Response 200 OK:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGci...",
    "tokenType":   "Bearer",
    "userId":      1,
    "name":        "System Admin",
    "email":       "admin@finance.com",
    "role":        "ADMIN"
  }
}
```

Use the `accessToken` in all subsequent requests:
```
Authorization: Bearer eyJhbGci...
```

| Status | Reason |
|--------|--------|
| 400 | Missing email or password |
| 401 | Wrong password or INACTIVE account |

---

### Users (`/users`) — Admin only

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/users` | List users. Params: `role`, `status`, `page`, `size` |
| `GET` | `/users/{id}` | Get user by ID |
| `POST` | `/users` | Admin-create user (can set any role) |
| `PUT` | `/users/{id}` | Update name / role / status |
| `POST` | `/users/{id}/deactivate` | Disable login |
| `POST` | `/users/{id}/activate` | Re-enable login |

> **Signup vs Admin Create:** `POST /auth/signup` is public and always creates a VIEWER.
> `POST /users` is admin-only and can assign any role.

---

### Financial Records (`/records`)

| Method | Path | Roles | Description |
|--------|------|-------|-------------|
| `GET` | `/records` | All | Filtered + paginated list |
| `GET` | `/records/{id}` | All | Single record |
| `POST` | `/records` | Admin | Create record |
| `PUT` | `/records/{id}` | Admin | Update record |
| `DELETE` | `/records/{id}` | Admin | Soft delete |

**GET /records query params:**
```
?type=INCOME | EXPENSE
?categoryId=2
?from=2024-01-01   &to=2024-12-31
?search=salary
?page=0            &size=20
?sortBy=transactionDate   &sortDir=desc
```

**Create record body:**
```json
{
  "amount":          5000.00,
  "type":            "INCOME",
  "categoryId":      1,
  "description":     "April salary",
  "transactionDate": "2024-04-30"
}
```

---

### Dashboard (`/dashboard`) — Analyst + Admin

#### `GET /dashboard/summary`
```
?from=2024-01-01&to=2024-12-31    (optional — defaults to last 12 months)
```
Returns: `totalIncome`, `totalExpenses`, `netBalance`, `totalRecords`, `incomeByCategory`, `expenseByCategory`, `recentActivity`, `monthlyTrends`.

---

### Categories (`/categories`)

| Method | Path | Roles | Description |
|--------|------|-------|-------------|
| `GET` | `/categories` | All | List all |
| `GET` | `/categories/{id}` | All | Get by ID |
| `POST` | `/categories` | Admin | Create |

---

### Error Response Shape

```json
{
  "status":      400,
  "error":       "Bad Request",
  "message":     "Validation failed. Please check the field errors.",
  "path":        "/api/auth/signup",
  "timestamp":   "2024-04-01T10:30:00",
  "fieldErrors": {
    "password": "Password must contain at least one uppercase letter...",
    "email":    "Must be a valid email address"
  }
}
```

| Status | Meaning |
|--------|---------|
| 400 | Validation failure or business rule violation |
| 401 | Wrong credentials, expired token, or no token sent |
| 403 | Authenticated but insufficient role |
| 404 | Resource or route not found |
| 405 | Wrong HTTP method for this endpoint |
| 409 | Duplicate email or category name |
| 500 | Unexpected server error |

---

## Database Schema

```
users
  id | name | email (unique) | password (bcrypt) | role | status | created_at | updated_at

categories
  id | name (unique) | description | created_at

financial_records
  id | amount | type | category_id (FK→categories) | description | transaction_date
   | created_by (FK→users) | updated_by (FK→users) | deleted | created_at | updated_at
```

**Indexes:** email, role, status on `users`; type, date, category, deleted on `financial_records`.

**Seeded on first start:**
- 10 categories: Salary, Freelance, Investment, Rent, Utilities, Groceries, Transport, Healthcare, Entertainment, Other
- 1 admin user: `admin@finance.com` / `Admin@123`

---

## Configuration Reference

| Key | Default | Description |
|-----|---------|-------------|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `finance_db` | Database name |
| `DB_USER` | `postgres` | DB username |
| `DB_PASSWORD` | `postgres` | DB password |
| `JWT_SECRET` | (hex key) | Base64-encoded 256-bit HS256 secret |
| `JWT_EXPIRATION_MS` | `86400000` | Token validity — 24 hours |
| `SERVER_PORT` | `8080` | HTTP port |

---

## Running Tests

```bash
# All tests — uses H2 in-memory DB, no Postgres needed
./mvnw test

# Single test class
./mvnw test -Dtest=UserServiceTest

# Coverage report → target/site/jacoco/index.html
./mvnw test jacoco:report
```

- **Unit tests** (`UserServiceTest`, `FinancialRecordServiceTest`) — Mockito, no Spring context
- **MVC slice tests** (`AuthControllerTest`) — `@WebMvcTest`, HTTP layer only

---

## Assumptions & Tradeoffs

| Area | Decision | Reason |
|------|----------|--------|
| **Signup role** | Always `VIEWER` | Prevents privilege escalation; Admin upgrades roles explicitly |
| **Token on signup** | Issued immediately | Avoids a second login roundtrip after registration |
| **Amount sign** | Always positive; direction from `type` | A negative INCOME is ambiguous and error-prone |
| **Self-deactivation** | Blocked at service layer | Prevents admins locking themselves out |
| **Future-dated records** | Rejected via `@PastOrPresent` | Prevents incorrect dashboard totals for current periods |
| **Category deletion** | Sets `category_id = NULL` (no cascade) | Preserves records even when categories are removed |
| **Password hashing** | BCrypt cost 12 | ~250ms per hash — good balance of security and UX |
| **Trend gaps** | Missing months filled with `0.00` | Frontend gets a continuous array with no gap-filling needed |
| **Page size cap** | Hard-capped at 100 | Prevents accidental expensive queries |
| **pgAdmin** | Behind `--profile tools` | Keeps default `docker compose up` lightweight |
| **Refresh tokens** | Not implemented | Can be added with a `refresh_tokens` table if needed |
| **Rate limiting** | Not implemented | Would use `bucket4j` or an API gateway in production |
