# AppTrack

A web app for South African students to keep track of their **bursary, internship, vacation work and graduate programme applications**: where they applied, what the deadlines are, and how far each application has got.

> Status: in active development. Accounts, login, the applications API, email deadline reminders and a React frontend are working. AWS deployment is next (see [Roadmap](#roadmap)).

## Why

Final-year students apply to dozens of programmes, each with its own deadline, portal and assessment stages. Spreadsheets get messy and deadlines get missed. AppTrack keeps every application in one place, sorted by the next deadline.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 25, JavaScript |
| Frontend | React 19, Vite |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation, Security, Mail, Scheduling) |
| Database | PostgreSQL 19 |
| Build | Maven (wrapper included) |
| Tests | JUnit 5, Mockito |

## Features (so far)

- Sign up and log in; passwords are stored as BCrypt hashes, never as plain text
- Each user sees and changes only their own applications
- Web dashboard at `http://localhost:8080`: stats, add form, status dropdown, days-left warnings
- Add, list, view, update and delete applications through a REST API
- Email reminders: a scheduled job runs every morning at 08:00 (SAST) and emails each user about "Not applied" deadlines 7 days and 1 day away; users can also request a summary on demand
- Each application stores company, programme, type, link, deadline, status and notes
- Status pipeline: `NOT_APPLIED` → `APPLIED` → `ASSESSMENT` → `INTERVIEW` → `OFFER` / `REJECTED`
- Applications are listed soonest-deadline first
- Input validation (company, programme, type and deadline are required)
- Created / updated timestamps set automatically

## API

All `/api/applications` endpoints need a logged-in user (session cookie).

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create an account (JSON: `email`, `name`, `password`) |
| POST | `/api/auth/login` | Log in (form fields: `email`, `password`) |
| POST | `/api/auth/logout` | Log out |
| GET | `/api/auth/me` | The logged-in user |
| POST | `/api/reminders/send-now` | Email me my "Not applied" deadlines in the next 7 days |


| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/applications` | List all applications, soonest deadline first |
| GET | `/api/applications/{id}` | Get one application |
| POST | `/api/applications` | Add an application |
| PUT | `/api/applications/{id}` | Update an application |
| DELETE | `/api/applications/{id}` | Delete an application |

Example: log in, then add an application (the cookie file keeps you logged in between calls)

```bash
curl -c cookies.txt -X POST localhost:8080/api/auth/login -d "email=you@example.com&password=yourpassword"

curl -b cookies.txt -X POST localhost:8080/api/applications \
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
4. Open `http://localhost:8080`, sign up and log in (simple built-in page).

**React frontend:** with the API running, open a second terminal (needs Node.js):

```bash
cd frontend
npm install
npm run dev
```

Then open `http://localhost:5173`. Vite passes every `/api` request on to Spring Boot on port 8080, so the login cookie works without any CORS setup.

**Email reminders (optional):** create a file called `local.properties` in the project folder (it is git-ignored) with a Gmail address and a Gmail [app password](https://myaccount.google.com/apppasswords):

```properties
spring.mail.username=you@gmail.com
spring.mail.password=your16letterapppassword
```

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
├── reminder/                         # daily deadline emails (scheduled job)
├── security/                         # login rules, password hashing
├── user/                             # accounts, sign-up endpoint
└── tracker/
    ├── JobApplication.java           # entity: one application (database table)
    ├── JobApplicationRepository.java # database access (Spring Data JPA)
    └── JobApplicationController.java # REST API

frontend/src/
├── api.js                            # every call to the Spring Boot API
├── App.jsx                           # shows login or the dashboard
└── components/                       # AuthForm, Dashboard, Stats, AddForm,
                                      # Reminders, ApplicationsTable
```

## Roadmap

- [x] Spring Boot + PostgreSQL setup
- [x] Applications REST API
- [x] Unit tests for the API
- [x] User accounts and login (Spring Security) so each user only sees their own applications
- [x] Simple web dashboard
- [x] React frontend: log in, list, add, change status, delete
- [x] Dashboard: counts per status, deadlines due in 7 days
- [x] Email reminders 7 days and 1 day before a deadline
- [ ] Deploy to AWS (Elastic Beanstalk + RDS)

## Author

**Mutshidzi Mulovhedzi**, IT in Business Systems student, Rosebank International South Africa
