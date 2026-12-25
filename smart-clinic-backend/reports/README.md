# Stimulsoft Reports.JAVA integration

The reporting API is branch-scoped on the server. It never accepts a branch identifier from the report request; the authenticated account determines the data scope.

## Included now

- JSON data endpoints: `/api/reports/data/overview`, `/api/reports/data/finance`, `/api/reports/data/inventory`, `/api/reports/data/doctors`.
- CSV exports: `/api/reports/finance.csv` and `/api/reports/inventory.csv`.
- Optional Stimulsoft renderer bridge for PDF and XLSX. The commercial SDK is deliberately an opt-in Maven profile and is not redistributed in this source archive.

## Activate Stimulsoft Reports.JAVA

1. Obtain the SDK and a valid license from Stimulsoft.
2. Set `STIMULSOFT_LICENSE_KEY` in the backend environment.
3. Activate the Maven profile: `mvn -Pstimulsoft package` (Windows: `mvnw.cmd -Pstimulsoft package`).
4. Create `.mrt` templates with Stimulsoft Designer and place them in the configured `REPORTS_TEMPLATES_DIRECTORY` (default `./reports`).
5. Each template must use a JSON data source named `SmartClinic`. The renderer registers the payload under this name before rendering.
6. Call `/api/reports/export/{reportKey}?format=pdf` or `format=xlsx`.

Report keys are restricted to letters, digits, underscore and hyphen. Templates are resolved only inside the configured template directory.

## Data contracts

The data endpoint returns a root object with `overview` and a report-specific collection:

- `overview`: KPI fields for the selected period and the authenticated user's scope.
- `finance`: `invoices[]` with invoice, patient, doctor, gross, discount, insurance, patientDue, paid, balance, status and issuedAt.
- `inventory`: `medicines[]` with medicineId, name, sku, category, unit, quantity, reorderLevel, unitPrice, expiryDate and active.
- `doctors`: `doctors[]` with doctorId, doctorName, specialty, branchId, appointments and completedAppointments.

The app does not ship Stimulsoft's proprietary runtime or prebuilt templates. PDF/XLSX export through Stimulsoft remains unavailable until the SDK, license and `.mrt` templates are supplied. CSV and JSON reporting work without those commercial assets.
