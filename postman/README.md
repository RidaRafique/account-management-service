# Postman Collection

Postman collection and environment for the Account Management Service API.

## Files

| File | Description |
|------|-------------|
| `Account-Management-Service.postman_collection.json` | Collection — Phase 0 through Phase 12, strict dependency chain |
| `Account-Management-Service.postman_environment.json` | Environment — pre-seeded variables (`baseUrl`, `apiKey`, `adminId`, etc.) |

## Import

1. Open Postman.
2. Click **Import** and select both JSON files.
3. In the top-right environment dropdown, select **Account Management Service - Local** (or whatever name Postman assigns).

## Environment Variables

| Variable | Default | Notes |
|----------|---------|-------|
| `baseUrl` | `http://localhost:8080` | Backend URL |
| `apiKey` | _(empty)_ | Must match `app.security.api-key` in `application.properties`; required for all requests except health |
| `jwtToken` | _(empty)_ | Auto-populated by the **Login** request (Phase 5) |
| `clientUsername` | `testuser` | Used by the **Login** request |
| `clientPassword` | _(secret)_ | Used by the **Login** request |
| `branchCode` | _(empty)_ | Auto-populated by **List Branches** (Phase 0) |
| `clientId` | _(empty)_ | Auto-populated by **Register Client** (Phase 1) |
| `employeeId` | _(empty)_ | Auto-populated by **Register Employee** (Phase 1) |
| `adminId` | `1` | Bootstrap admin user ID |
| `accountId` | _(empty)_ | Auto-populated by **Request Account Opening** (Phase 7) |
| `transactionId` | _(empty)_ | Auto-populated by **Request Transaction** (Phase 9) |
| `toAccountNumber` | _(empty)_ | Secondary account number (Phase 6) |

Most entity IDs are auto-populated by test scripts as the collection runs.

## Run Order

The collection is organized into **Phases** that form a strict dependency chain. Run them top-to-bottom in the Postman runner (or via the Collection Runner), not grouped by resource type.

### Phase 0 — Sanity + Reference Data
- Health Check
- List Branches (saves `branchCode`)

### Phase 1 — Create Primary Entities
- Register Client (saves `clientId`)
- Register Employee (saves `employeeId`)

### Phase 2 — Create Secondary Entities
- Register Client 2 (saves `clientId2`)
- Register Employee 2 (saves `employeeId2`)

### Phase 3-4 — Approve Primary Entities
- Approve/Reject Employee Registration (needs `employeeId`)
- Approve/Reject Client Registration (needs `clientId`)

### Phase 5 — Login
- Login (saves `jwtToken`)

### Phase 6 — Approve Secondary Entities
- Approve Client 2 Registration
- Approve Employee 2 Registration
- Open Account 2 (Client 2) (saves `accountId2`, `accountNumber2`)
- Approve Account 2 Opening

### Phase 7 — Primary Client Account
- Request Account Opening (saves `accountId`)
- List Pending Accounts
- Approve/Reject Account Opening

### Phase 8 — Read-Only Profile Checks
- My Profile (Client, Employee, Admin)
- Get Client / Employee by Id
- List All Clients / Employees
- List Pending Registrations

### Phase 9 — Transaction Flow
- Request Deposit (fund own account) (saves `depositTransactionId`)
- List Pending Transactions (Deposit)
- Approve/Reject Transaction (Deposit)
- Request Transaction (Transfer to `accountId2`) (saves `transactionId`)
- List Pending Transactions (Transfer)
- Approve/Reject Transaction (Transfer)
- Transaction History
- Transfer Recipient History

### Phase 10 — Deactivation Requests (Maker-Checker, Primary Entities)
- Request Account Deactivation
- Pending Account Deactivations
- Approve/Reject Account Deactivation
- Request Client Deactivation
- Pending Client Deactivations
- Approve/Reject Client Deactivation
- Request Own Deactivation (Employee)
- Pending Employee Deactivation Requests
- Approve/Reject Employee Deactivation

### Phase 11 — Direct Deactivation (Admin, Secondary Entities)
- Deactivate Account (direct) — targets `accountId2`
- Deactivate Client (direct) — targets `clientId2`
- Deactivate Employee (direct) — targets `employeeId2`

### Phase 12 — Extras (State-Independent / Conflicting)
- Deactivate Account (self) — **conflicts with Phase 10**; run one or the other, not both
- Dashboard Statistics (Employee)
- Dashboard Statistics (Admin)
- Login - Invalid Body (expects 400)
- Get Client By Id - Unknown Id (expects responseCode `2`)
- Any Endpoint - No API Key (expects 401)

## Important Notes

- **Auth header**: The collection uses the `apikey` auth type, which sends `apikey: {{apiKey}}` as a header. This bypasses role checks server-side, so any request can be run regardless of role.
- **Phase 10 vs Phase 12**: Both **Request Account Deactivation** (Phase 10) and **Deactivate Account (self)** (Phase 12) act on `{{accountId}}`. Only one can succeed per run — skip one of them.
- **Deposit before Transfer**: New accounts open with a 0 balance. The **Request Deposit** step must be approved before **Request Transaction** runs, otherwise the transfer will fail with "Insufficient balance".
- **Error responses**: The API returns HTTP 200 with a `responseCode` field in the body for both success and business errors. Check `responseHeader.responseCode` (`0` = success, `2` = no data, `400` = invalid params, `401` = unauthorized).
