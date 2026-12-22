# Mini Helpdesk

Ticket management system: Spring Boot 3 REST API + React (Vite) + PostgreSQL.

## Prerequisites
- Java 21 (Temurin), no global Maven needed (use `./mvnw`)
- PostgreSQL 16
- Node.js 20+ (frontend)

## Database setup (once)
```bash
psql -d postgres -c "create role helpdesk login password 'helpdesk'"
psql -d postgres -c "create database helpdesk owner helpdesk"
```
Connection settings come from env vars with local defaults:
`DB_URL` (default `jdbc:postgresql://localhost:5432/helpdesk`), `DB_USERNAME` (`helpdesk`), `DB_PASSWORD` (empty).
If your Postgres requires a password (e.g. on Windows), set `DB_PASSWORD` before running.

## Run the backend
```bash
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```
- Hello check: http://localhost:8080/api/hello?name=You
- Swagger UI: http://localhost:8080/swagger-ui.html

## Run tests
```bash
cd backend && ./mvnw test
```

## Layout
```
backend/    Spring Boot API (com.company.helpdesk)
frontend/   React + Vite app (Day 6)
database/   seed-data.sql
docs/       architecture.md, api-documentation.md
```
