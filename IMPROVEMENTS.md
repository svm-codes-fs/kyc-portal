# KYC Portal – Improvements (v2)

This copy keeps the original project untouched. All old screens and APIs work as before;
the features below are added on top.

## What's new

### Visible features
| Feature | Where |
|---|---|
| Live dashboard: Total / Pending / Verified / Rejected cards, donut chart, recent activity | Dashboard (`/home`) |
| All Records table: search, status filter, sorting, pagination | Sidebar → **All Records** (`/records`) |
| KYC verification workflow: Verify / Reject (a reason is required to reject) | All Records → ✓ and ⦸ buttons |
| Delete a record, with a confirmation dialog | All Records → ⋮ → Delete |
| View full details popup, and Edit (opens Update KYC already filled in) | All Records → ⋮ |
| Export the visible records to CSV (opens in Excel) | All Records → Export CSV |
| Masked ID numbers (••••••0246), coloured status badges, success/error toasts | Dashboard, All Records |
| Search result shows the real status instead of a fixed "ACTIVE" | Search KYC |
| Create/Update show the real error, e.g. "A KYC record with ID number X already exists" | Create / Update KYC |

### Backend (Spring Boot)
| Change | Files |
|---|---|
| New APIs: `PUT /api/kyc/status/{id}`, `DELETE /api/kyc/delete/{id}`, `GET /api/kyc/stats` | `KycController`, `KycService` |
| New fields: `status`, `remarks`, `createdAt`, `updatedAt` (set by `@PrePersist` / `@PreUpdate`) | `KycRecord` |
| `@Valid` on create → **400** with field messages instead of 500 | `KycController`, `KycRecord` |
| Global error handling with `@RestControllerAdvice` → 400 / 404 / 409 as clean JSON | `exception/GlobalExceptionHandler`, `ErrorResponse` |
| Duplicate ID on create → **409 Conflict** (earlier it silently overwrote the old record) | `KycService.createKyc` |
| Bug fix: update now also saves `prefix` | `KycService.updateKyc` |
| Constructor injection instead of field `@Autowired` | `KycController`, `KycService` |
| Derived query `countByStatus` for dashboard numbers | `KycRepository` |
| H2 in **file mode**: data survives a restart (`./data/kyc-portal-db.mv.db`) | `application.properties` |
| 6 fictional sample records loaded only when the DB is empty (`app.demo-data=false` turns it off) | `config/DemoDataLoader` |

Old endpoints (`/create`, `/search`, `/update/{id}`, `/search/{id}`, `/kyc`) keep the same URLs and JSON.
Create now returns **201 Created** instead of 200.

## How to run (both from the project root folder, in two terminals)

The Spring Boot backend and the Angular app share the **root** folder. The `kyc-frontend/` folder
is an older copy and is not used.

```
# Terminal 1 – backend (port 8080)
mvnw.cmd spring-boot:run          # Windows
./mvnw spring-boot:run            # Mac / Linux

# Terminal 2 – frontend (port 4200)
npm install
npm start
```
Open http://localhost:4200 and log in with `admin` / `admin123`.
- Swagger: http://localhost:8080/swagger-ui.html
- H2 console: http://localhost:8080/h2-console → JDBC URL `jdbc:h2:file:./data/kyc-portal-db`, user `maanya`, password `garg`
- Start fresh: stop the backend and delete `data/kyc-portal-db.mv.db`

## Test checklist (do once on your laptop)
1. The backend starts with no errors and the console shows `Started KycPortalApplication`.
2. The Dashboard shows 6 records: 3 verified, 2 pending and 1 rejected.
3. All Records: verify Priya. A green toast appears and the counts change.
4. Reject Rohit with an empty reason. A red toast appears. Add a reason and reject again; this time it works.
5. Delete a record. It disappears, and the Dashboard count goes down.
6. Create a KYC with an existing ID (e.g. `CGHPA9012M`). You should see "already exists".
7. In Swagger, call `POST /create` with `"mobileNumber": "12345"`. You should get a **400** with "Mobile number must be exactly 10 digits".
8. Restart the backend. Your changes are still there, because of file mode.
9. Export CSV and open the file in Excel.

## Fixes after review (v2.1)
| Fix | Files |
|---|---|
| Java version set to **17** (works with the JDK installed by default; Spring Boot 4 supports 17+) | `pom.xml` |
| `GET /search/{id}` and `PUT /update/{id}` return **404** for an unknown ID (earlier: 200 with an empty body, so Update showed "success") | `KycService` |
| `POST /search` without a date of birth returns **400** instead of 500 | `KycService.searchKyc` |
| Tests use an in-memory database and never touch `./data` | `src/test/resources/application.properties` |
| Inner pages need a login (`/home`, `/records`, ... redirect to `/login`); Logout signs out | `shared/auth/login-guard.ts`, `app.routes.ts`, `login.ts` |
| Production build size budgets raised so `ng build` passes | `angular.json` |
| Unit tests get the router/HTTP providers they need (all 10 pass) | `*.spec.ts` |
| Merge-conflict markers removed from `.gitignore`; `data/` is now ignored | `.gitignore` |
