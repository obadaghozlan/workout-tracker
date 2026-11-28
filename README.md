# Workout Tracker
![CI](https://github.com/obadaghozlan/workout-tracker/actions/workflows/ci.yml/badge.svg)

A REST API for logging gym workouts. Users register, log in, record training sessions with their exercises, build reusable workout templates, and look up their personal records.

![Swagger UI showing the Workout Tracker API](docs/swagger-ui.png)

## Tech stack

- Java 21, Spring Boot 4
- Spring Security with stateless JWT authentication
- Spring Data JPA / Hibernate, PostgreSQL
- Flyway for versioned database migrations
- Bean Validation, centralized error handling
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, `@DataJpaTest` (H2)
- Docker and Docker Compose
- GitHub Actions for continuous integration

## Features

- Register and log in; the API returns a signed JWT
- Create, list, view, update and delete workout sessions, each with its exercises
- Add, update and delete exercises within a session
- Look up your personal record (heaviest weight) for any exercise
- Create, list, view and delete workout templates, and start a session from one
- Every user can only see and change their own data
- Paginated session lists (`pageNo` and `pageSize` query parameters)
- Versioned database schema managed by Flyway migrations
- Interactive API documentation with Swagger UI (see below)
- Automated build and tests on every push with GitHub Actions

## Run with Docker

You only need Docker, with no Java or Maven installed.

1. Clone the repo:

   ```bash
   git clone https://github.com/obadaghozlan/workout-tracker.git
   cd workout-tracker
   ```

2. Create your `.env` file from the template and fill in the values:

   ```bash
   cp .env.example .env
   ```

   | Variable | Meaning |
   |---|---|
   | `DB_USERNAME` | Postgres user |
   | `DB_PASSWORD` | Postgres password (pick any) |
   | `JWT_SECRET` | Base64 string of at least 32 random bytes |

   Generate a secret on macOS / Linux:

   ```bash
   openssl rand -base64 32
   ```

   Or on Windows PowerShell:

   ```powershell
   [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
   ```

3. Start the app and database:

   ```bash
   docker compose up --build
   ```

The API is then available at `http://localhost:8080`. Stop it with `Ctrl+C`; `docker compose down` removes the containers and keeps the data, and `docker compose down -v` also deletes the database.

## Run locally without Docker

Requirements: JDK 21 and a running PostgreSQL with a `workoutdb` database.

```bash
export DB_PASSWORD=your-password
export JWT_SECRET=your-base64-secret
./mvnw spring-boot:run
```

On Windows PowerShell, use `$env:DB_PASSWORD = "..."` and `.\mvnw spring-boot:run`. `DB_USERNAME` defaults to `postgres` and `DB_URL` to `jdbc:postgresql://localhost:5432/workoutdb`.

## API documentation

With the app running, open the interactive docs at **http://localhost:8080/swagger-ui.html**. The raw OpenAPI spec is at `http://localhost:8080/v3/api-docs`.

To try the protected endpoints in Swagger UI:

1. Call `POST /api/auth/register`, then `POST /api/auth/login`, and copy the `token` from the response.
2. Click **Authorize**, paste the token (without the `Bearer ` prefix), and confirm.
3. Call any endpoint.

## API overview

All endpoints except `/api/auth/**` and the Swagger pages need the header `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Log in, returns a JWT |
| GET | `/api/sessions?pageNo=0&pageSize=10` | List your sessions, paginated (`pageNo` starts at 0) |
| POST | `/api/session` | Create a session, with optional exercises |
| GET | `/api/session/{id}` | Get one session |
| PUT | `/api/session/{id}` | Update a session's date, location, duration and notes (exercises are not changed; use the exercise endpoints) |
| DELETE | `/api/session/{id}` | Delete a session |
| POST | `/api/exercises/{sessionId}/exercises` | Add exercises to a session |
| GET | `/api/exercises/{sessionId}/exercises` | List a session's exercises |
| PUT | `/api/exercises/{id}` | Update an exercise |
| DELETE | `/api/exercises/{id}` | Delete an exercise |
| GET | `/api/exercises/{name}/pr` | Personal record for an exercise |
| POST | `/api/workoutTemplate/createTemplate` | Create a workout template with at least one exercise |
| GET | `/api/workoutTemplate/all` | List your templates |
| GET | `/api/workoutTemplate/{id}` | Get one template |
| DELETE | `/api/workoutTemplate/{id}` | Delete a template (sessions already started from it are kept) |
| POST | `/api/workoutTemplate/{tempId}/start` | Start a session from a template (weights start at 0) |

### Example

Register and log in:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

Create a session with the returned token:

```bash
curl -X POST http://localhost:8080/api/session \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "date": "2026-11-09",
    "gymLocation": "City Gym",
    "durationMinutes": 60,
    "notes": "Push day",
    "exercises": [
      {"name": "Bench Press", "sets": 4, "reps": 8, "weightKg": 80}
    ]
  }'
```

### Errors

Errors come back as JSON in the form `{"message": "...", "status": 400}`:

| Status | When |
|---|---|
| 400 | Validation failed |
| 401 | Missing or invalid token, or wrong credentials |
| 404 | Resource not found, or it belongs to another user |
| 409 | Username already taken |

## Tests

```bash
./mvnw test
```

Repository tests use `@DataJpaTest` on in-memory H2, and service tests use Mockito. Tests never touch your real database. Flyway is disabled in tests, which build their schema from the entities.

## Database migrations

The schema is managed by Flyway. Migrations live in `src/main/resources/db/migration` as `V1__init.sql`, `V2__...sql`, and so on, and run automatically on startup. Hibernate runs with `ddl-auto=validate`, so it only checks that the entities match the schema and never changes it. To change the schema, add a new migration file and never edit one that has already been applied.

## Project structure

```
src/main/java/com/workout/workout_tracker
├── auth/         registration and login
├── controllers/  REST endpoints
├── services/     business logic
├── repository/   Spring Data JPA repositories
├── entity/       JPA entities
├── dtos/         request and response objects
├── security/     JWT filter, utilities, security config
└── exception/    custom exceptions and global handler
```

## Roadmap

- Controller and integration tests with Testcontainers
- Progress and statistics endpoints
- Deployment with a public demo
