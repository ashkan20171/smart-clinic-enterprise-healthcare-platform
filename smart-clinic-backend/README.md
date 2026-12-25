# Smart Clinic Backend

A modular clinic-management REST API built with Java 17 and Spring Boot 3.5.

## Included modules
- **Patients**: patient registration, update, delete, lookup and name/phone search.
- **Doctors**: doctor directory, specialty filtering, active/inactive state and consultation fees.
- **Appointments**: scheduling, date filtering, status transitions and doctor time-conflict prevention.
- **Medical records**: patient-linked diagnosis, treatment, prescription and clinical notes.
- **Dashboard**: clinic totals and appointment status metrics.
- **Authentication & authorization**: persistent users, BCrypt password hashing, signed JWT access tokens, role-based endpoint permissions and account-to-profile linking.
- **Medical-record privacy**: doctors can access only records assigned to their linked doctor profile; patients can read only their own records; receptionists cannot access medical records; only administrators can delete records.
- **Audit trail**: records successful and failed service mutations with actor, action, resource, request path and timestamp; administrators can search recent events.
- **Billing**: appointment-based invoices, discounts, insurance coverage, partial/full payments, outstanding balances, doctor settlements and financial summaries.
- **Insurance**: provider directory and patient policy validity/coverage calculations.
- **Financial exports**: date-filtered invoice CSV export for finance teams.
- **Platform**: request validation, consistent API errors, OpenAPI/Swagger, Actuator health endpoint, H2 development database and PostgreSQL support.
- **Accounting & treasury (Stage 25)**: double-entry ledger, accrual supplier bills, bank account registry, manual statement reconciliation, insurer remittances, fixed-asset straight-line depreciation, manual tax liability postings and fiscal-period locking.

## Roles and access
- `ADMIN`: user administration and access to all clinic modules.
- `DOCTOR`: patients, doctors, appointments, medical records and dashboard.
- `RECEPTIONIST`: patients, doctors, appointments and dashboard; no medical-record endpoints.
- `PATIENT`: appointment endpoints and read-only access to medical records linked to their patient profile.

The initial administrator is created on first startup using `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD`. The password must contain at least 12 characters. Existing accounts are not overwritten on later restarts.

## Requirements
- JDK 17+
- Maven 3.9+ (or use `./mvnw`)

## Run locally (H2)
Set the bootstrap administrator password and a unique JWT signing secret before starting.

Linux/macOS:
```bash
export APP_ADMIN_USERNAME=clinic-admin
export APP_ADMIN_PASSWORD='use-a-long-unique-password'
export JWT_SECRET='use-a-random-secret-with-at-least-32-characters'
./mvnw spring-boot:run
```

Windows PowerShell:
```powershell
$env:APP_ADMIN_USERNAME="clinic-admin"
$env:APP_ADMIN_PASSWORD="use-a-long-unique-password"
$env:JWT_SECRET="use-a-random-secret-with-at-least-32-characters"
.\mvnw.cmd spring-boot:run
```

The app starts at `http://localhost:8080`. H2 persists to `./data/smartclinic`. To enable the H2 browser console for local development only, set `H2_CONSOLE=true`; visit `/h2-console` and use JDBC URL `jdbc:h2:file:./data/smartclinic`, username `sa`, blank password.

## PostgreSQL / Docker
Set `APP_ADMIN_PASSWORD` and `JWT_SECRET` in the shell or a local `.env` file (never commit `.env`), then run:
```bash
docker compose up --build
```

The Compose file uses PostgreSQL 16. Replace local database credentials before any shared or production deployment. For PostgreSQL outside Compose, set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `DDL_AUTO`, `APP_ADMIN_USERNAME`, `APP_ADMIN_PASSWORD` and `JWT_SECRET`.

## Authentication workflow
1. Sign in with the bootstrap administrator:
```http
POST /api/auth/login
Content-Type: application/json

{"username":"clinic-admin","password":"your-password"}
```
2. The response includes `accessToken`, `tokenType`, `expiresAt`, `username` and `role`.
3. Send the token on protected API requests:
```http
Authorization: Bearer <accessToken>
```
4. Create staff and patient accounts as an administrator:
```http
POST /api/users
Authorization: Bearer <admin-access-token>
Content-Type: application/json

{"username":"doctor.one","password":"a-unique-password-12","role":"DOCTOR"}
```

Available roles: `ADMIN`, `DOCTOR`, `RECEPTIONIST`, `PATIENT`. Admin-only user endpoints: `GET /api/users`, `POST /api/users`, `PATCH /api/users/{id}/enabled`, `PUT /api/users/{id}/profile`. Current-user endpoint: `GET /api/auth/me`.

After creating a doctor or patient record and a corresponding user, link the account to its profile (the profile type must match the account role):
```http
PUT /api/users/2/profile
Authorization: Bearer <admin-access-token>
Content-Type: application/json

{"profileType":"DOCTOR","profileId":5}
```
For a patient account, use `{"profileType":"PATIENT","profileId":12}`. Unlinked DOCTOR/PATIENT accounts are intentionally denied access to clinical records.

JWT tokens are stateless access tokens. Default lifetime is 30 minutes and can be changed with `JWT_EXPIRATION_MINUTES` (allowed range: 5–1440). There is no refresh-token or token-revocation flow in this release; disable a user to prevent future requests with their token from authenticating.

## API documentation
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`
- Health: `http://localhost:8080/actuator/health`

## Main endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/login` | Authenticate and issue JWT |
| GET | `/api/auth/me` | Current authenticated account |
| GET/POST | `/api/users` | List or create users (ADMIN) |
| PATCH | `/api/users/{id}/enabled` | Enable/disable user (ADMIN) |
| PUT | `/api/users/{id}/profile` | Link a DOCTOR/PATIENT account to its profile (ADMIN) |
| GET | `/api/audit-logs` | Browse audit events with optional username/page/size filters (ADMIN) |
| GET/POST | `/api/patients` | List/search or create patients |
| GET/PUT/DELETE | `/api/patients/{id}` | Read, update or delete a patient |
| GET/POST | `/api/doctors` | List/filter or create doctors |
| GET/PUT/DELETE | `/api/doctors/{id}` | Read, update or delete a doctor |
| GET/POST | `/api/appointments` | List by date or schedule an appointment |
| GET/PUT/DELETE | `/api/appointments/{id}` | Read, edit or delete an appointment |
| PATCH | `/api/appointments/{id}/status` | Change appointment status |
| GET/POST | `/api/medical-records` | List/filter or create medical records |
| GET/PUT/DELETE | `/api/medical-records/{id}` | Read, update or delete a medical record |
| GET | `/api/dashboard` | Dashboard summary |
| GET/POST | `/api/billing/invoices` | List invoices or create from an appointment (POST body includes appointmentId, discount, dueDate) |
| GET | `/api/billing/invoices/{id}` | Invoice details and balance |
| GET | `/api/billing/invoices/{id}/print` | RTL printable invoice; use browser Print / Save as PDF |
| POST | `/api/billing/invoices/{id}/payments` | Record a cash/card/transfer/online payment |
| GET | `/api/billing/invoices/{id}/payments` | Payment history for an invoice |
| GET/POST | `/api/billing/insurance/providers` | List/create insurance providers (ADMIN) |
| POST | `/api/billing/insurance/policies` | Attach an insurance policy to a patient |
| POST | `/api/billing/settlements` | Calculate a doctor settlement for a period (ADMIN) |
| PATCH | `/api/billing/settlements/{id}/settle` | Mark settlement as paid (ADMIN) |
| GET | `/api/billing/reports/summary?start=YYYY-MM-DD&end=YYYY-MM-DD` | Financial summary |
| GET | `/api/billing/reports/invoices.csv?start=YYYY-MM-DD&end=YYYY-MM-DD` | Download invoice CSV export |

## Billing workflow
1. Create an insurance provider as an administrator: `POST /api/billing/insurance/providers` with `{"name":"Example Health","coveragePercent":70}`.
2. Attach a patient policy: `POST /api/billing/insurance/policies` with patient/provider IDs, policy number and validity dates.
3. Create an invoice for an existing appointment: `POST /api/billing/invoices` with `{"appointmentId":1,"discount":0,"dueDate":"2026-12-31"}`. The service uses the doctor's consultation fee and applies an active policy valid on the appointment date.
4. Record one or more payments: `POST /api/billing/invoices/{id}/payments` with amount, method (`CASH`, `CARD`, `BANK_TRANSFER`, `ONLINE`) and optional reference. Overpayments are rejected.
5. Review the financial summary or download a CSV for a date range.
6. Administrators can calculate and mark doctor settlements for a period using a configured share percentage. Settlement revenue is based on collected invoice payments for completed appointments.

Billing endpoints are available to `ADMIN` and `RECEPTIONIST`; insurance-provider administration and doctor settlements are restricted to `ADMIN`. Insurance coverage is calculated from the provider's configured percentage; actual insurer adjudication, claim submission and direct payment reconciliation are not integrated.

## Tests
```bash
./mvnw test
```

The tests include application startup, successful login, anonymous access rejection, JWT-protected access, audit logging, and invoice balance/status calculations.

## Important security and production notes
- Use HTTPS and a cryptographically random `JWT_SECRET` of at least 32 characters. Keep secrets outside source control.
- This release enforces doctor/patient ownership for medical-record endpoints. Billing access is staff-only; appointment ownership and patient self-service invoice access remain future work. Refresh-token rotation/revocation, rate limiting, backup/restore drills, encryption/key management, database migrations (Flyway/Liquibase), real insurer claim integration, payment-gateway integration, and a privacy/legal review remain before production.
- Audit trails intentionally exclude request bodies and clinical text. Restrict database access and define a retention policy for audit logs before production.
- Do not expose the H2 console outside local development.
- `ddl-auto=update` is convenient for development only; use a controlled migration strategy in production.

## Stage 5 — Notifications & Patient Feedback (v1.4.0)

This stage adds a database-backed notification queue and patient feedback.

### Notification behavior
- Appointment creation queues SMS and email confirmation messages.
- Upcoming appointments queue SMS and email reminders (default: 24 hours before the appointment).
- Cancelling an appointment queues cancellation messages.
- The scheduler processes due messages in batches of up to 100.
- Failed provider calls are retried with exponential backoff; after the configured maximum attempts, the message moves to `DEAD`.
- Message templates are stored in the database and seeded on first startup. Templates support `{{patientName}}`, `{{doctorName}}`, `{{appointmentDate}}`, and `{{appointmentId}}`.

**Important delivery limitation:** the default non-production `LoggingNotificationProvider` only writes a delivery request to the application log. It does not send real SMS or email. Before production, implement `NotificationProvider` using a real email/SMS gateway and register that bean under the `production` profile. The application intentionally has no fake SMTP/SMS success behavior in production.

### Notification configuration
```properties
notifications.dispatch-delay-ms=15000
notifications.max-attempts=5
notifications.reminders-enabled=true
notifications.reminder-minutes=1440
```
Environment overrides: `NOTIFICATION_DISPATCH_DELAY_MS`, `NOTIFICATION_MAX_ATTEMPTS`, `NOTIFICATION_REMINDERS_ENABLED`, `NOTIFICATION_REMINDER_MINUTES`.

### Notification APIs (ADMIN)
- `GET /api/notifications?page=0&size=20` — recent queue entries and delivery states.
- `GET /api/notifications/templates` — list message templates.
- `PUT /api/notifications/templates/{id}` — update subject, body, and enabled state.

### Patient feedback APIs
- `POST /api/feedback` — PATIENT role only; feedback is associated with the authenticated user's linked patient profile, never a patient ID supplied by the caller.
- `GET /api/feedback?page=0&size=20` — ADMIN only.

Example: `{ "rating": 5, "comment": "The clinic team was helpful." }`

### Operational notes
- Notification records contain contact details and message content. Restrict database/log access, define retention and deletion policies, and avoid logging message bodies or full recipient identifiers.
- Configure a real provider, verified sender identities, consent/opt-out handling, and jurisdiction-specific privacy requirements before sending messages to patients.
- Reminder scheduling uses the server's local time zone when converting appointment local date-times to instants. Set the server time zone explicitly for deployments serving a defined region.
- The scheduled dispatcher is suitable for a single application instance. For multi-instance deployments, add a database claim/lock strategy or an external queue to prevent two instances processing the same pending message.


## Frontend CORS
Set `CORS_ALLOWED_ORIGINS` to a comma-separated allow-list of trusted frontend origins (default development origin: `http://localhost:5173`). Wildcard origins are not used.


## Stage 7 — Role-restricted write operations (v1.6.0)

Write operations for patients, doctors, appointments, and medical records now have explicit HTTP-method-specific role rules. See `../README-STAGE7.md` for the role matrix and frontend details. These route-level rules complement, but do not replace, record-level ownership checks in the medical-record service.

## Stage 8 — Clinical Profiles, Documents, Labs & Referrals (v1.7.0)

### Profile
- `GET /api/profile/me` returns the authenticated account and its linked doctor or patient profile. It does not expose password hashes or unrelated user records.

### Patient documents
- `GET /api/clinical/documents` lists documents (patients see their own; administrators may filter by `patientId`; doctors must supply a patient ID).
- `POST /api/clinical/documents` accepts multipart fields `patientId`, optional `category`, and `file`.
- `GET /api/clinical/documents/{id}/download` downloads an authorized document.
- Allowed content types: PDF, JPEG, PNG. Maximum size: 10 MB. Files are stored outside static web roots under `CLINIC_DOCUMENTS_DIRECTORY` (default `./private-uploads`) using generated storage keys.
- Uploads are available to ADMIN and DOCTOR. A doctor can upload only for a patient with whom the doctor has a medical-record relationship. Patients can view/download only their own documents.

### Lab results
- `GET /api/clinical/labs` lists results. A patient sees their own results; a doctor sees results ordered by that doctor; administrators may filter by `patientId`.
- `POST /api/clinical/labs` creates a lab result for an existing patient and doctor. Doctors may create only under their linked doctor profile.

### Referrals
- `GET /api/clinical/referrals` lists referrals visible to the authenticated user.
- `POST /api/clinical/referrals` creates a referral. Doctors may refer only under their own profile. Administrators must supply `fromDoctorId` as well as `patientId`, `toDoctorId`, and `reason`.

### Security and deployment notes
- Clinical routes require JWT authentication. Clinical document/lab/referral creation is restricted to ADMIN and DOCTOR.
- Set `CLINIC_DOCUMENTS_DIRECTORY` to a private, backed-up volume in production. Do not serve this directory through a web server or public static route.
- File extension is not trusted; the API checks the uploaded MIME type and uses a random storage key. Production deployments should additionally scan files for malware, verify actual file signatures, encrypt storage, and enforce retention/consent policies.
- The current implementation is a single-node local storage adapter. Use private object storage and authorization-aware signed downloads for multi-instance production deployments.


## Stage 9 — Pharmacy & Inventory
See `../README-STAGE9.md` (or the root `README-STAGE9.md`) for pharmacy, stock movement, prescription APIs, role permissions, and setup instructions.


## Stage 16 — Reporting & Analytics (v2.5.0)

- Branch-scoped report summaries: `/api/reports/overview?start=YYYY-MM-DD&end=YYYY-MM-DD`.
- Doctor performance: `/api/reports/doctors?start=YYYY-MM-DD&end=YYYY-MM-DD`.
- Stimulsoft-ready JSON data: `/api/reports/data/{overview|finance|inventory|doctors}`.
- CSV exports: `/api/reports/finance.csv` and `/api/reports/inventory.csv`.
- Optional Stimulsoft PDF/XLSX renderer: `/api/reports/export/{reportKey}?format=pdf|xlsx`.

All report endpoints are restricted to ADMIN and RECEPTIONIST and use the authenticated account's branch scope. The optional Stimulsoft Reports.JAVA SDK is activated with `-Pstimulsoft`; a valid license and `.mrt` templates are required. No proprietary SDK or license is redistributed. See `reports/README.md` for setup and data contracts.
