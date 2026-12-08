# CareerBoost

Resume Builder and Career Portal — Java 21 + Spring Boot 3.5 + PostgreSQL + JWT + Swagger.

## Requirements
- JDK 21+
- Maven 3.9+
- PostgreSQL 15+ (optional for a quick demo, see "Run without PostgreSQL")

## Database
```sql
CREATE DATABASE careerboost;
```
Environment variables (defaults in brackets):
- `DB_URL` [`jdbc:postgresql://localhost:5432/careerboost`]
- `DB_USERNAME` [`postgres`]
- `DB_PASSWORD` [`postgres`]
- `JWT_SECRET` — at least 32 characters, **set your own in production**
- `JWT_EXPIRATION_MS` [`86400000`] — 24 h

## Run
```bash
mvn clean verify          # build + all tests (tests use in-memory H2, no PostgreSQL needed)
mvn spring-boot:run
```

### Run without PostgreSQL (demo)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
Data lives in memory and is lost on restart. The `h2` (and `demo`) profile fills the database with sample data:

| Role | Email | Password |
|---|---|---|
| Employer | `hr@kaspi-demo.kz` | `password123` |
| Candidates | `dana@demo.kz`, `arman@demo.kz`, `aigerim@demo.kz`, `timur@demo.kz`, `madina@demo.kz` | `password123` |

### Run with Docker (PostgreSQL included)
```bash
docker compose up --build
```
Starts PostgreSQL 16 and the app on http://localhost:8080 (with demo data; set `SPRING_PROFILES_ACTIVE=` to start empty).

## Open
- Web UI: http://localhost:8080/ — landing, registration, login, dashboard
  - Candidate: create / edit / delete resumes, preview in CLASSIC or MODERN, print / save as PDF
  - Employer: browse all resumes, filter by skill (quick chips or search)
- Swagger: http://localhost:8080/swagger-ui.html (press **Authorize** and paste the token)

## Auth
POST `/api/auth/register` → `201`
```json
{"email":"candidate@example.com","password":"password123","role":"CANDIDATE"}
```
POST `/api/auth/login` → `200`
```json
{"email":"candidate@example.com","password":"password123"}
```
Use the returned token as `Authorization: Bearer <token>`.
Roles: `CANDIDATE` (default), `EMPLOYER`. Emails are case-insensitive.

## Resume API
| Method | Path | Role | Notes |
|---|---|---|---|
| POST | `/api/resumes` | CANDIDATE | `201 Created` |
| GET | `/api/resumes` | CANDIDATE / EMPLOYER | candidate: own resumes; employer: all, `?skill=Java` filter (exact skill: `Java` ≠ `JavaScript`) |
| GET | `/api/resumes/{id}` | CANDIDATE / EMPLOYER | candidate only own |
| GET | `/api/resumes/{id}/preview?template=MODERN` | CANDIDATE / EMPLOYER | returns an HTML fragment rendered by the template (user text is HTML-escaped) |
| PUT | `/api/resumes/{id}` | CANDIDATE | own only |
| DELETE | `/api/resumes/{id}` | CANDIDATE | own only, `204 No Content` |
| GET | `/api/templates` | public | `["CLASSIC","MODERN"]` |

Body:
```json
{
  "title":"Java Developer",
  "fullName":"Aruzhan Example",
  "email":"candidate@example.com",
  "summary":"Junior Java developer",
  "skills":"Java, Spring Boot, PostgreSQL"
}
```
`title` and `fullName` are required.

### Errors
All errors are JSON `{"error": "..."}`; validation errors also contain `fields`.
`400` validation / unknown template · `401` no or invalid token, wrong password · `403` wrong role ·
`404` resume not found (or belongs to someone else) · `409` email already registered.

## Patterns
- **Strategy** — `ClassicTemplateStrategy`, `ModernTemplateStrategy` render a resume differently.
- **Factory** — `ResumeTemplateFactory` picks the strategy by key; used by the preview endpoint.
- **Observer** — `ResumeService` publishes `ResumeChangedEvent`; `ResumeEventListener` logs it after commit.

## Tests
27 JUnit 5 tests: strategies, factory, JWT (expiry, wrong key), and `ApiIntegrationTest`
(MockMvc + H2) covering register/login, CRUD, roles, ownership, error codes, skill search, preview and XSS escaping.
CI runs `mvn clean verify` on pushes and pull requests.
