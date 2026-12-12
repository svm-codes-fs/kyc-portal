# KYC Portal

A team project: a KYC (know your customer) records portal with a Spring Boot REST API and an Angular dashboard. Staff can create, search, update, verify or reject and delete KYC records, and the dashboard shows counts by status and the most recently changed records.

My part was the KYC search (a Spring Data JPA query on ID type, ID number, date of birth and case-insensitive name, with optional gender and last-name filters, plus the search page), the update flow (the `PUT` endpoint and the pre-filled edit form, including a fix for the name prefix being dropped on update) and the dashboard's recent-activity log.

## Stack

- Backend: Java 17, Spring Boot, Spring Data JPA, Bean Validation, H2 (file mode, so data survives a restart), Swagger UI
- Frontend: Angular 21 with Angular Material

## API

All routes are under `/api/kyc`.

| Method | Path | What it does |
|---|---|---|
| GET | `/kyc` | List all records |
| POST | `/create` | Create a record (201; 400 on invalid fields, 409 on a duplicate ID number) |
| POST | `/search` | Search by ID type, ID number, date of birth and name |
| GET | `/search/{idNumber}` | Get one record (404 if missing) |
| PUT | `/update/{idNumber}` | Update a record (404 if missing) |
| PUT | `/status/{idNumber}` | Verify or reject; rejecting needs a reason |
| DELETE | `/delete/{idNumber}` | Delete a record |
| GET | `/stats` | Totals by status for the dashboard |

Errors come back as JSON from a `@RestControllerAdvice` handler.

## Running locally

The backend and the Angular app share the root folder. Run them in two terminals:

```bash
./mvnw spring-boot:run
```

```bash
npm install
```

```bash
npm start
```

Open http://localhost:4200 and sign in with `admin` / `admin123` (a demo-only login checked in the browser). Six fictional sample records are loaded when the database is empty. Swagger UI is at http://localhost:8080/swagger-ui.html, and `proxy.conf.json` forwards `/api` to port 8080 during development.

To start with an empty database, stop the backend and delete `data/kyc-portal-db.mv.db`.

## Deployment

`render.yaml` and the `Dockerfile` deploy the backend to Render; `vercel.json` builds the Angular app on Vercel and forwards `/api/...` to the Render service. On Render's free tier the server sleeps when idle and data resets on redeploy, and the demo login does not protect the API, so don't put real documents in a deployed copy.
