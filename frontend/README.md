# Account Management Console (frontend)

React + Vite + Bootstrap 5 frontend for the Account Management Service backend. Three role-based dashboards — Client, Employee, Admin — covering the approval-gated workflows: employee signup (admin-approved), client signup (employee-approved), client-requested account opening (employee-approved), transactions (employee-verified), and deactivation requests (employee/admin-approved, with admin direct bypass).

## Stack

- React 18.3, Vite 5.4, React Router 6
- Bootstrap 5.3, Axios

## Setup

```bash
npm install
# create .env with VITE_API_BASE_URL, VITE_API_KEY, and VITE_CHANNEL_ID
npm run dev
```

Runs on `http://localhost:5173` by default — matches the backend's CORS config.

## Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_API_BASE_URL` | `http://localhost:8080` | Backend base URL |
| `VITE_API_KEY` | _(required)_ | Fallback static key used before login (must match `app.security.api-key`) |
| `VITE_CHANNEL_ID` | `WAPP` | Injected as `channelId` query param on every request |

## Approval chain — run order matters

1. **Employee signs up** at `/employee-onboarding` → starts `PENDING`, cannot log in yet
2. **Admin approves the employee** (Admin dashboard → Employees tab)
3. **Client signs up** at `/register` → starts `PENDING`, cannot log in yet
4. **Employee approves the client** (Employee dashboard → Clients tab)
5. **Client requests an account** (Client dashboard → request account)
6. **Employee approves the account** (Employee dashboard → Accounts tab)
7. **Client submits a transaction** → employee verifies (Employee dashboard → Transactions tab)

## Deactivation workflows

### Self-service deactivation (Client)

1. **Client requests deactivation** — from Client dashboard (Profile > Deactivate, or Accounts > Deactivate account)
2. **Employee reviews pending deactivation requests** — Employee dashboard → Deactivations tab (filter by type: Client or Account)
3. **Employee approves or rejects** the deactivation decision

### Employee deactivation request

1. **Employee requests own deactivation** — from Employee dashboard (Profile > Deactivate)
2. **Admin reviews pending requests** — Admin dashboard → Employee Deactivations tab
3. **Admin approves or rejects** the deactivation decision

### Admin direct deactivation (bypass)

Admin can directly deactivate any entity without maker-checker approval:
- **Employees** — Admin dashboard → Employees tab → Deactivate
- **Clients** — Admin dashboard → Clients tab → Deactivate
- **Accounts** — Admin dashboard → Accounts tab → Deactivate

## Important notes

**JWT authentication.** `POST /v1/auth/login` now returns a signed JWT token alongside the user profile. The token is stored in `sessionStorage` (tab-isolated) and attached as `Authorization: Bearer <token>` on every subsequent request. Tokens expire after 24 hours.

**Each browser tab has its own session.** `sessionStorage` is used instead of `localStorage`, so you can open multiple tabs and log in as different roles simultaneously — useful for demonstrating the full approval and deactivation workflows without logging in and out repeatedly.

**Public routes redirect logged-in users.** `/login`, `/register`, and `/employee-onboarding` redirect to the user's dashboard if they are already logged in.

**Login is shared across all roles.** The `/v1/auth/login` endpoint accepts CLIENT, EMPLOYEE, and ADMIN credentials. The frontend routes to the correct dashboard based on the `role` field in the JWT response.

**Both signup flows end at a pending-approval screen**, not an automatic login, since the new account starts `PENDING`.

## Project structure

```
src/
 ├── api/
 │    ├── httpClient.js        axios instance — injects requestId + channelId, unwraps responseDetails
 │    ├── authApi.js           login, registerClient, registerEmployee
 │    ├── clientApi.js          profile, accounts, requestAccount, transactions, deactivation requests
 │    ├── employeeApi.js       clients, accounts, transactions (verify), deactivation requests
 │    └── adminApi.js          employees, clients (list + decide), client lookup helpers, deactivation admin
 ├── context/
 │    └── AuthContext.jsx      session state (userId, role, username) + JWT stored in sessionStorage
 ├── components/
 │    ├── layout/              AppNavbar, AppSidebar, ProtectedRoute (redirects logged-in users)
 │    ├── shared/              StatusBadge, Money, LoadingButton, DecisionActions,
 │    │                        ClientLookupPanel, EmployeeLookupPanel, DeactivationActionModal,
 │    │                        ProfileDeactivationButton, ProfileSummary, MetricCard, Alerts
 │    ├── employee/            CreateEmployeeForm, ClientDirectoryTable,
 │    │                        PendingAccountsQueue, PendingTransactionsQueue,
 │    │                        PendingClientDeactivationsQueue, PendingAccountDeactivationsQueue
 │    └── admin/               EmployeeDirectoryTable, PendingEmployeeDeactivationsQueue
 ├── pages/
 │    ├── LoginPage.jsx                    ← public (redirects to dashboard if already logged in)
 │    ├── RegisterPage.jsx                 ← public (redirects to dashboard if already logged in)
 │    ├── EmployeeOnboardingPage.jsx       ← public (redirects to dashboard if already logged in)
 │    ├── client/    ClientDashboard       (profile, accounts, request account, new transaction, history, deactivate)
 │    ├── employee/  EmployeeDashboard     (Clients directory + approve, Accounts queue, Transactions queue, Deactivations queue)
 │    └── admin/     AdminDashboard        (Employees directory + approve, Clients directory + decide, Accounts queue, Deactivations queue, statistics)
 ├── App.jsx         routing
 ├── main.jsx        entry point
 └── theme.css       design tokens
```

## Testing against the backend

Run the backend first and confirm it's healthy:

```bash
curl http://localhost:8080/api/service/health
```

Then follow the Postman collection (`postman/account-management-service-v2.postman_collection.json`) run order to seed data, and use the UI to walk through the same approval and deactivation chains described above.