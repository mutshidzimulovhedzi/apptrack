# AppTrack

A web app for South African students to keep track of their **bursary, internship, vacation work and graduate programme applications**: where they applied, what the deadlines are, and how far each application has got.

> Status: in active development. The REST API for applications is working; login, a React frontend, email deadline reminders and AWS deployment are next (see [Roadmap](#roadmap)).

## Why

Final-year students apply to dozens of programmes, each with its own deadline, portal and assessment stages. Spreadsheets get messy and deadlines get missed. AppTrack keeps every application in one place, sorted by the next deadline.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation) |
| Database | PostgreSQL 19 |
| Build | Maven (wrapper included) |
| Tests | JUnit 5, Mockito |

## Features (so far)

- Add, list, view, update and delete applications through a REST API
- Each application stores company, programme, type, link, deadline, status and notes
- Status pipeline: `NOT_APPLIED` → `APPLIED` → `ASSESSMENT` → `INTERVIEW` → `OFFER` / `REJECTED`
- Applications are listed soonest-deadline first
- Input validation (company, programme, type and deadline are required)
- Created / updated timestamps set automatically

## API

Base URL: `http://localhost:8080/api/applications`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/applications` | List all applications, soonest deadline first |
| GET | `/api/applications/{id}` | Get one application |
| POST | `/api/applications` | Add an application |
| PUT | `/api/applications/{id}` | Update an application |
| DELETE | `/api/applications/{id}` | Delete an application |

Example: add an application

```bash
curl -X POST localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{"company":"Standard Bank","programme":"IT Graduate Programme 2027","type":"GRADUATE_PROGRAMME","deadline":"2027-03-31","status":"NOT_APPLIED"}'
```

Allowed `type` values: `BURSARY`, `INTERNSHIP`, `GRADUATE_PROGRAMME`, `VACATION_WORK`.

## Running it locally

**Requirements:** Java 25 and PostgreSQL running on port 5432.

1. Create the database:
   ```bash
   psql -c "CREATE DATABASE apptrack;"
   ```
2. Set your database user in `src/main/resources/application.properties` (`spring.datasource.username` / `password`).
3. Start the app:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Open `http://localhost:8080/api/applications`.

The table is created automatically on first start.

## Running the tests

```bash
./mvnw test
```

The controller tests use Mockito, so they don't need the database. The application context test does, so start PostgreSQL first.

## Project structure

```
src/main/java/com/mutshidzi/apptrack/
├── ApptrackApplication.java          # app entry point
└── tracker/
    ├── JobApplication.java           # entity: one application (database table)
    ├── JobApplicationRepository.java # database access (Spring Data JPA)
    └── JobApplicationController.java # REST API
```

## Roadmap

- [x] Spring Boot + PostgreSQL setup
- [x] Applications REST API
- [x] Unit tests for the API
- [ ] User accounts and login (Spring Security) so each user only sees their own applications
- [ ] React frontend: list, add, edit, change status
- [ ] Dashboard: counts per status, next 5 deadlines
- [ ] Email reminders 7 days and 1 day before a deadline
- [ ] Deploy to AWS (Elastic Beanstalk + RDS)

## Author

**Mutshidzi Mulovhedzi**, IT in Business Systems student, Rosebank International South Africa
