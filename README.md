# Main Project — Backend

Spring Boot 4.0.1 + Java 21 + PostgreSQL (with optional H2/MySQL override) REST API starter template with JWT authentication, CORS, Swagger UI, Actuator health checks, and sample CRUD endpoints.

## Prerequisites

- **Java 21** (JDK 21)
- **PostgreSQL** (running on `127.0.0.1:5432`) — *or* use in-memory H2 for quick testing with zero DB setup
- **Git**

*(No global Maven installation needed — the Maven Wrapper `mvnw` / `mvnw.cmd` is included.)*

## Folder Structure

```text
backend/
├── src/main/java/com/app/template/
│   ├── config/        # CorsConfig, SecurityConfig
│   ├── controller/    # HealthController, AuthController, ItemController
│   ├── dto/           # Request/response records (AuthDtos, ItemDtos)
│   ├── entity/        # JPA entities (UserEntity, ItemEntity)
│   ├── exception/     # GlobalExceptionHandler, AppException, ResourceNotFoundException
│   ├── filter/        # JwtAuthFilter
│   ├── repository/    # UserRepository, ItemRepository
│   ├── service/       # CustomUserDetailsService, AuthService, ItemService
│   └── util/          # JwtUtil (HS256)
├── src/main/resources/
│   └── application.yaml   # Single config file (reads overrides from .env)
├── src/test/java/         # Integration tests (runs against H2)
├── .env.example           # Environment variable template
├── mvnw / mvnw.cmd        # Maven Wrapper scripts
└── pom.xml
```

## Setup Guide

### 1. Clone the repository

```powershell
git clone -b feature/initial-setup https://github.com/harshavardhan3108/main-project-backend.git
cd main-project-backend
```

### 2. Create the PostgreSQL database

Create an empty database named `app_db`:

- **Using pgAdmin 4:** Expand **Servers → PostgreSQL → Databases** → right-click → **Create → Database…** → name it `app_db`.
- **Using `psql`:**
  ```powershell
  psql -U postgres -h 127.0.0.1 -p 5432 -c "CREATE DATABASE app_db;"
  ```

Hibernate automatically creates the `app_users` and `items` tables on startup (`ddl-auto: update`).

### 3. Configure environment variables

Copy `.env.example` to `.env`:

```powershell
Copy-Item .env.example .env
```

Open `.env` and fill in your credentials (never commit `.env` — it is in `.gitignore`):

```env
SERVER_PORT=8095

DB_HOST=127.0.0.1
DB_PORT=5432
DB_NAME=app_db
DB_USER=postgres
DB_PASSWORD=your_postgres_password

# Replace with a random 32+ character string in production
JWT_SECRET=replace-this-with-a-random-32-plus-char-secret-key
JWT_EXPIRATION_MS=2592000000

SWAGGER_ENABLED=true
LOG_LEVEL=DEBUG
```

> **Quick test without PostgreSQL (H2 in-memory):**
> Uncomment the `DB_URL`, `DB_DRIVER`, `DB_USER`, `DB_PASSWORD`, and `H2_CONSOLE_ENABLED=true` lines in `.env`.

### 4. Run the backend

If your system default Java is not JDK 21, point `JAVA_HOME` to JDK 21 first:

```powershell
$env:JAVA_HOME = "C:\path\to\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

Start the server:

```powershell
.\mvnw.cmd spring-boot:run        # Windows
# ./mvnw spring-boot:run          # macOS / Linux
```

Run tests:

```powershell
.\mvnw.cmd test
```

## Useful URLs

| Endpoint | URL |
| --- | --- |
| **API Base URL** | `http://localhost:8095/api` |
| **Health & DB Status** | `http://localhost:8095/api/health` |
| **Swagger UI** | `http://localhost:8095/api/swagger-ui.html` |
| **H2 Console** *(only if enabled)* | `http://localhost:8095/api/h2-console` |

## Built-in API Endpoints

| Method | Path | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Public | Backend & database connectivity status |
| `POST` | `/api/auth/signup` | Public | Register a new user and return JWT |
| `POST` | `/api/auth/login` | Public | Authenticate user and return JWT |
| `GET` | `/api/auth/me` | Bearer JWT | Get current authenticated user |
| `POST` | `/api/auth/refresh` | Bearer JWT | Issue a fresh JWT |
| `POST` | `/api/auth/logout` | Bearer JWT | Logout endpoint |
| `GET` | `/api/items` | Bearer JWT | List current user's items |
| `POST` | `/api/items` | Bearer JWT | Create an item |
| `PUT` | `/api/items/{id}` | Bearer JWT | Update an item |
| `PATCH` | `/api/items/{id}/toggle` | Bearer JWT | Toggle item completion |
| `DELETE` | `/api/items/{id}` | Bearer JWT | Delete an item |

## Production Notes

- Set a strong random `JWT_SECRET` (32+ characters).
- Set `SWAGGER_ENABLED=false` to disable public API docs.
- Add your deployed frontend domain to `app.cors.allowed-origins` in `src/main/resources/application.yaml`.
