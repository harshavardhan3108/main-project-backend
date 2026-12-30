# Main Project — Backend

## Setup

1. **Clone the repo**
   ```powershell
   git clone -b feature/initial-setup https://github.com/harshavardhan3108/main-project-backend.git
   cd main-project-backend
   ```

2. **Create the PostgreSQL database**
   - Create a database named `app_db` in PostgreSQL (`127.0.0.1:5432`).

3. **Configure `.env`**
   ```powershell
   Copy-Item .env.example .env
   ```
   Update `DB_USER`, `DB_PASSWORD`, and `JWT_SECRET` in `.env`.

4. **Run the server** *(requires Java 21)*
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(On macOS/Linux: `./mvnw spring-boot:run`)*

Backend runs at `http://localhost:8095/api`.
