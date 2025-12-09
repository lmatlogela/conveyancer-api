# Conveyancer Backend

Spring Boot 3 + Postgres backend for the Flutter conveyancer portal.

## How to run

1. Ensure PostgreSQL is running and create a database:

   ```sql
   CREATE DATABASE conveyancer;
   ```

2. Update `src/main/resources/application.properties` with your DB credentials and a proper Base64-encoded JWT secret.

3. Build and run:

   ```bash
   mvn clean spring-boot:run
   ```

The API will be available at `http://localhost:8080`.

Authentication:
- `POST /api/auth/login` with `email` and `password` returns a JWT.
- Use `Authorization: Bearer <token>` for subsequent secured requests.
# conveyancer-api
