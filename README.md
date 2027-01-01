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
On Windows, set the password in PowerShell before running the backend or tests:
```powershell
$env:DB_PASSWORD = "your-password"
```
## Sample data
Start the backend once so the tables are created, then run this from the project's top folder:
```powershell
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -h localhost -U helpdesk -d helpdesk -f database/seed-data.sql
```

## Run the backend
```bash
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```
- Hello check: http://localhost:8080/api/hello?name=You
- Swagger UI: http://localhost:8080/swagger-ui.html

## Run with Docker
Runs the whole app and its own PostgreSQL database. Only Docker is needed, not Java, Node.js or PostgreSQL.
```bash
docker compose up --build       # then open http://localhost:8080
```
Add the sample data from a second terminal, once the app is running:
```bash
docker compose exec -T db psql -U helpdesk -d helpdesk < database/seed-data.sql
```
`docker compose down` stops it and keeps the data. `docker compose down -v` also deletes the data.

## Run tests
```bash
cd backend && ./mvnw test
```

## Deploy
See [docs/deploy-aws.md](docs/deploy-aws.md).

## Layout
```
backend/    Spring Boot API (com.company.helpdesk)
frontend/   React + Vite app (Day 6)
database/   seed-data.sql
docs/       architecture.md, api-documentation.md
postman/    Postman collection
```
