# Experiment 7 — Role-Based Authorization with Spring Boot

A complete **Role-Based Access Control (RBAC)** backend built with Spring Boot and Spring Security.  
Users are stored in an H2 in-memory database with BCrypt-encoded passwords, and every API endpoint is protected based on role.

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/example/experiment7/
│   │   ├── config/
│   │   │   └── SecurityConfig.java          ← RBAC rules, HTTP Basic Auth, 401/403 handling
│   │   ├── controller/
│   │   │   ├── AuthController.java          ← POST /api/auth/login
│   │   │   ├── UserController.java          ← Public + User endpoints
│   │   │   └── AdminController.java         ← Admin-only endpoints
│   │   ├── dto/
│   │   │   ├── LoginRequest.java
│   │   │   └── LoginResponse.java
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   └── Role.java
│   │   ├── repository/
│   │   │   └── UserRepository.java
│   │   ├── service/
│   │   │   ├── CustomUserDetailsService.java
│   │   │   └── AuthService.java
│   │   └── Experiment7Application.java
│   └── resources/
│       ├── application.properties           ← H2 datasource + JPA config
│       └── data.sql                         ← Seed users (BCrypt passwords)
└── pom.xml
```

---

## 🔐 Security Design

| Endpoint | Access |
|----------|--------|
| `GET /api/public/hello` | Public — no auth |
| `POST /api/auth/login` | Public — returns user info on valid credentials |
| `GET /api/user/profile` | `ROLE_USER` or `ROLE_ADMIN` |
| `GET /api/admin/dashboard` | `ROLE_ADMIN` only |
| `GET /api/admin/users` | `ROLE_ADMIN` only |

- **401 Unauthorized** — request has no credentials
- **403 Forbidden** — credentials are valid but role is insufficient

---

## 👤 Test Users

| Username | Password | Role |
|----------|----------|------|
| `user1` | `user123` | `ROLE_USER` |
| `admin1` | `admin123` | `ROLE_ADMIN` |

Passwords are stored as **BCrypt** hashes in `data.sql`.

---

## 🚀 Running the Application

### Prerequisites
- Java 17+
- Maven 3.8+

### Start

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080**.

### H2 Console (Dev)
Visit http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:rbacdb`  
Username: `sa` | Password: *(leave blank)*

---

## 🧪 Postman Testing Guide

### Authentication Method
All secured endpoints use **HTTP Basic Auth**.  
In Postman → Authorization tab → select **Basic Auth** → enter username + password.

---

### Case 1 — Login with valid credentials

```
POST http://localhost:8080/api/auth/login
Body (JSON):
{
  "username": "user1",
  "password": "user123"
}
```

**Expected: 200 OK**
```json
{
  "message": "Login successful",
  "username": "user1",
  "role": "ROLE_USER"
}
```

📸 Screenshot: `screenshots/01-login-success.png`

---

### Case 2 — Login with invalid credentials

```
POST http://localhost:8080/api/auth/login
Body (JSON):
{
  "username": "user1",
  "password": "wrongpassword"
}
```

**Expected: 401 Unauthorized**
```json
{
  "error": "Invalid username or password"
}
```

📸 Screenshot: `screenshots/02-login-fail.png`

---

### Case 3 — Access public endpoint (no auth)

```
GET http://localhost:8080/api/public/hello
```

**Expected: 200 OK** (no auth needed)
```json
{
  "message": "This is a public endpoint — no authentication required."
}
```

---

### Case 4 — USER accessing user endpoint

```
GET http://localhost:8080/api/user/profile
Authorization: Basic Auth → user1 / user123
```

**Expected: 200 OK**
```json
{
  "message": "Welcome, authenticated user!",
  "username": "user1",
  "role": "ROLE_USER"
}
```

📸 Screenshot: `screenshots/03-user-endpoint-success.png`

---

### Case 5 — USER attempting admin endpoint (403)

```
GET http://localhost:8080/api/admin/dashboard
Authorization: Basic Auth → user1 / user123
```

**Expected: 403 Forbidden**

📸 Screenshot: `screenshots/04-user-denied-admin.png`

---

### Case 6 — ADMIN accessing admin endpoint

```
GET http://localhost:8080/api/admin/dashboard
Authorization: Basic Auth → admin1 / admin123
```

**Expected: 200 OK**
```json
{
  "message": "Welcome, admin! You have full access.",
  "username": "admin1",
  "role": "ROLE_ADMIN",
  "stats": { "totalUsers": 2, "activeUsers": 2, "adminUsers": 1 }
}
```

📸 Screenshot: `screenshots/05-admin-success.png`

---

### Case 7 — No authentication (401)

```
GET http://localhost:8080/api/user/profile
(No Authorization header)
```

**Expected: 401 Unauthorized**

📸 Screenshot: `screenshots/06-no-auth-401.png`

---

## 🛠️ Key Implementation Details

### BCrypt Password Encoding
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

### Role-Based URL Authorization
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/public/**").permitAll()
    .requestMatchers("/api/auth/**").permitAll()
    .requestMatchers("/api/user/**").hasAnyRole("USER", "ADMIN")
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .anyRequest().authenticated()
)
```

### Custom 401 for Missing Auth
```java
.exceptionHandling(ex -> ex
    .authenticationEntryPoint(
        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
)
```
Without this, Spring Security defaults to a 302 redirect to a login page instead of returning 401.

---

## 📸 Screenshots

| # | File | Description |
|---|------|-------------|
| 1 | `screenshots/01-login-success.png` | POST /api/auth/login → 200 |
| 2 | `screenshots/02-login-fail.png` | POST /api/auth/login invalid → 401 |
| 3 | `screenshots/03-user-endpoint-success.png` | user1 GET /api/user/profile → 200 |
| 4 | `screenshots/04-user-denied-admin.png` | user1 GET /api/admin/dashboard → 403 |
| 5 | `screenshots/05-admin-success.png` | admin1 GET /api/admin/dashboard → 200 |
| 6 | `screenshots/06-no-auth-401.png` | No auth → 401 |

---

## 📚 Dependencies

| Dependency | Purpose |
|-----------|---------|
| `spring-boot-starter-web` | REST API |
| `spring-boot-starter-security` | Authentication & Authorization |
| `spring-boot-starter-data-jpa` | Database access |
| `h2` | In-memory database |
| `lombok` | Boilerplate reduction |
