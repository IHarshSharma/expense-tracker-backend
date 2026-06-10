# expense-tracker-backend

Spring Boot REST API for the Expense Tracker app. JWT-based auth, PostgreSQL, runs on port 8080.

## Stack

- Java 17
- Spring Boot 3.2
- Spring Security + JJWT
- Spring Data JPA + PostgreSQL
- Lombok

## Setup

### 1. Create the database

```sql
CREATE DATABASE expensetracker;
```

Hibernate handles table creation on first run (`ddl-auto=update`). If you prefer to run DDL manually, use `src/main/resources/schema.sql`.

### 2. Edit `application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/expensetracker
spring.datasource.username=postgres
spring.datasource.password=yourpassword

# Must be at least 32 characters for HS256
app.jwt.secret=changethis_to_a_long_random_secret_key
app.jwt.expiration-ms=86400000
```

### 3. Run

```bash
mvn spring-boot:run
```

Or build a jar:

```bash
mvn clean package -DskipTests
java -jar target/expense-tracker-backend-1.0.0.jar
```

## API

### Auth

```
POST /api/auth/register   { name, email, password }
POST /api/auth/login      { email, password }
```

Both return `{ token, name, email }`.

### Expenses

All require `Authorization: Bearer <token>`.

```
GET    /api/expenses
POST   /api/expenses
PUT    /api/expenses/{id}
DELETE /api/expenses/{id}
GET    /api/expenses/summary
```

### Quick test

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","password":"secret123"}'

# Add expense (replace TOKEN)
curl -X POST http://localhost:8080/api/expenses \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"Lunch","amount":12.50,"category":"Food","date":"2024-06-10"}'
```

## Package layout

```
com.expensetracker
├── config/       SecurityConfig, JwtConfig, GlobalExceptionHandler
├── controller/   AuthController, ExpenseController
├── service/      AuthService, ExpenseService
├── repository/   UserRepository, ExpenseRepository
├── model/        User, Expense
├── dto/          LoginRequest, RegisterRequest, ExpenseDTO, AuthResponse
└── security/     JwtTokenProvider, JwtAuthenticationFilter
```

## Notes

- Passwords are BCrypt-hashed.
- Each user can only access their own expenses — enforced at the service layer, not just via query filters.
- CORS allows all origins by default. Tighten `allowedOriginPatterns` before going to production.
