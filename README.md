# Account Management Service

Full-stack account management system with maker-checker (approval) workflows. Built with a Quarkus (Java 17) backend and a React + Vite + Bootstrap 5 frontend. Three role-based dashboards — Client, Employee, Admin — cover registration approvals, account opening, transactions, and deactivation workflows.

## Architecture

- **Backend**: Quarkus 3.20.1, Java 17, MySQL
- **Frontend**: React 18, Vite 5, React Router 6, Bootstrap 5, Axios
- **Auth**: JWT (24h expiry), stateless, role-based access

## Roles

| Role | Dashboard | Capabilities |
|------|-----------|-------------|
| CLIENT | Client dashboard | Register, view profile/accounts, request accounts, submit transactions, request deactivations |
| EMPLOYEE | Employee dashboard | Approve client/employee registrations, approve accounts, verify transactions, review deactivation requests |
| ADMIN | Admin dashboard | Approve/reject registrations, approve accounts, verify transactions, direct deactivation (bypass), view statistics |

## Key Features

- **Approval-gated workflows** — maker-checker pattern with `PENDING` → `APPROVED`/`REJECTED`
- **Deactivation workflows** — self-service and admin-directed deactivation for clients, accounts, and employees
- **JWT authentication** — tokens stored in `sessionStorage` (tab-isolated), shared login across roles
- **Public route redirects** — logged-in users are redirected away from `/login`, `/register`, `/employee-onboarding`

## Screenshots

| Client Dashboard | Employee Dashboard | Admin Dashboard |
|-----------------|-------------------|-----------------|
| ![Client](docs/screenshots/client-dashboard.png) | ![Employee](docs/screenshots/employee-dashboard.png) | ![Admin](docs/screenshots/admin-dashboard.png) |

## Quick Start

### Backend

```bash
mvn quarkus:dev
```

Backend runs on `http://localhost:8080`. Requires MySQL on `localhost:3306`.

Hibernate auto-creates/updates the schema on startup (`quarkus.hibernate-orm.database.generation=update`). The DDL in `src/main/resources/schema-reference.sql` is provided for reference only.

Run the stored procedures manually once (they are **not** auto-executed by Quarkus/Hibernate):

```bash
mysql -u root -p account_service_db < src/main/resources/stored-procedures.sql
```

Re-run that file whenever the procedures change.

### Frontend

```bash
cd frontend
npm install
# create .env with VITE_API_BASE_URL, VITE_API_KEY, and VITE_CHANNEL_ID
npm run dev
```

Frontend runs on `http://localhost:5173`.

## Project Structure

```
account-management-service/
├── README.md
├── pom.xml                        # Maven project config (Quarkus, Java 17)
├── src/
│   └── main/
│       ├── java/com/company/accountmanagement/
│       │   ├── controller/        REST API controllers
│       │   ├── config/            Filters (ApiKeyAuthFilter) and bootstrap (AdminUserSeeder)
│       │   ├── service/           Business logic (BankingWorkflowService)
│       │   │   └── impl/          Service implementation
│       │   ├── entity/            JPA entities
│       │   ├── dto/               Request/response DTOs
│       │   │   └── banking/       Banking-specific DTOs
│       │   ├── repository/        JPA repositories
│       │   ├── exception/         Custom exceptions
│       │   │   └── mapper/        JAX-RS exception mappers
│       │   └── util/              Helpers (ResponseHeaderBuilder, RoleGuard, JwtUtil, PasswordEncoder)
│       └── resources/
│           ├── application.properties
│           ├── schema-reference.sql
│           └── stored-procedures.sql
├── frontend/                      # React + Vite + Bootstrap 5 SPA
│   ├── README.md
│   ├── src/
│   │   ├── api/                   Axios-based API clients
│   │   ├── components/            React components (layout, shared, role-specific)
│   │   ├── context/               AuthContext (JWT + session state)
│   │   └── pages/                 Route-level page components
│   └── ...
├── docs/                           # Architecture diagrams and documentation
│   ├── screenshots/                # Dashboard screenshots for README
│   ├── Process Flow Diagrams/      # Per-role approval and transaction flows
│   ├── Use Case Diagrams/          # Client, Employee, Admin use cases
│   ├── DFD Diagram.png             # Data flow diagram
│   └── Account_Management_Service_API_Doc.docx
├── postman/                       # Postman collection and environment
└── .env                           # Environment variables (not committed)
```

## Testing

1. Start the backend and confirm health: `curl http://localhost:8080/api/service/health`
2. Start the frontend: `npm run dev`
3. Use the Postman collection (`postman/account-management-service-v2.postman_collection.json`) to seed data and walk through workflows