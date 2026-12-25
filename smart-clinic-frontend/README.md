# Smart Clinic Frontend — Stage 25 (v3.4.0)

A responsive React + TypeScript frontend for the Smart Clinic Spring Boot backend, including the Stage 25 treasury, tax, fixed-asset and fiscal-period workspace.

## Requirements
- Node.js 20.19+ or 22.12+
- The Stage 5 backend running at `http://localhost:8080`

## Run
```bash
npm install
cp .env.example .env
npm run dev
```
Open `http://localhost:5173`.

For Windows PowerShell, copy the environment file with:
```powershell
Copy-Item .env.example .env
```

## Production build
```bash
npm run typecheck
npm run build
npm run preview
```

## Configuration
Set `VITE_API_BASE_URL` to the backend API base URL, e.g. `https://clinic.example.com/api`.
The backend must allow CORS for the frontend origin. The frontend does not weaken backend security; JWT is sent as a Bearer token and the backend remains the source of authorization truth.

## Implemented screens
- Login (JWT)
- Dashboard with live backend KPIs and appointment status breakdown
- Patients, doctors, appointments, medical records, billing, notifications, feedback, and users data views
- Create forms for patients, doctors, appointments, medical records, and invoices
- Search within the currently loaded data, refresh, responsive sidebar, dark theme, Persian-first RTL layout, theme switch

## API compatibility notes
The UI uses the endpoints present in Stage 5: `/auth/login`, `/dashboard`, `/patients`, `/doctors`, `/appointments`, `/medical-records`, `/billing/invoices`, `/notifications`, `/feedback`, and `/users`.
Create payloads use the Stage 5 request DTO field names. Some backend operations are role-restricted; if a role cannot access a screen's API, the backend response is displayed rather than bypassed.

## Security and production notes
- JWT is stored in browser localStorage in this starter. For a production deployment handling health data, prefer a backend-managed Secure, HttpOnly, SameSite cookie or a carefully designed BFF session architecture, plus CSP and strict HTTPS.
- Do not expose this frontend directly to the public internet until TLS, CORS allow-listing, rate limits, secure session storage, and privacy controls are configured.
- Medical data is not cached as demo content. Empty states and API errors are shown explicitly.
- This frontend is an operational starting point, not a certified medical device or a compliance certification.


## Stage 7 updates
- Edit/delete actions for supported operational records.
- Monthly appointment calendar based on backend appointment data.
- Role-aware action visibility and native date/time fields.
- See `../README-STAGE7.md` for details and known limitations.

## Stage 8 screens
- Profile page (`/api/profile/me`) shows the authenticated user's linked profile.
- Lab results page reads `/api/clinical/labs` and allows authorized clinicians to add results.
- Referrals page reads `/api/clinical/referrals` and allows authorized clinicians to create referrals.
- Patient documents page lists the authenticated patient's own documents; administrators can upload PDF/JPEG/PNG files for a patient (max 10 MB).


## Stage 9 — Pharmacy & Inventory
See `../README-STAGE9.md` (or the root `README-STAGE9.md`) for pharmacy, stock movement, prescription APIs, role permissions, and setup instructions.


## Stage 16 — Reports & Analytics

- Branch-aware reporting workspace for platform and branch administrators.
- Date-range filters and KPI summaries for patients, doctors, appointments, finance, inventory and audit activity.
- Doctor performance table.
- Finance and inventory CSV downloads.
- Optional Stimulsoft PDF/XLSX actions; backend SDK, license and report templates must be configured first.

## Stage 18 – Operational Insights
The Reports workspace now includes branch-scoped appointment trend estimates and inventory replenishment signals. See the root `README-STAGE18.md` for methodology and limitations.
