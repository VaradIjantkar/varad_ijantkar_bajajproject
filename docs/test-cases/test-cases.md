# Test cases

Test evidence for the Simple Banking App: manual UI cases, backend unit tests and an automated
Postman/Newman API run.

## Test environment

- All five components running: registry `:8761`, gateway `:8080`, customer `:8082`,
  banking `:8083`, UI `:4200`
- MySQL 8.4 with Flyway sample data (3 customers, 3 accounts, 2 transactions)
- Browser: Chromium (headless) at <http://localhost:4200>
- API base URL: `http://localhost:8080`
- Test user: `aarav.sharma@example.com` / `password123`
- Dates: executed on 10–11 December 2026

Evidence files:

- UI screenshots: [`../screenshots/`](../screenshots/)
- API run report: [`postman-run.txt`](postman-run.txt)
- Automated tests: `backend/*/src/test/java`

## UI and API cases

| ID | Scenario | Precondition | Steps | Input | Expected | Actual | Result | Evidence |
|---|---|---|---|---|---|---|---|---|
| TC-01 | Login with valid credentials | Logged out | Open `/login`, submit the form | `aarav.sharma@example.com` / `password123` | Redirect to dashboard, greeting "Hi, Aarav" | Redirected, greeting shown | Pass | `../screenshots/03-dashboard.png` |
| TC-02 | Login with wrong password | Logged out | Submit the login form with a wrong password | `wrong-password` | `401 Invalid email or password` shown, no redirect | Message shown, stayed on login | Pass | UI check; `postman-run.txt` (401) |
| TC-03 | Login field validation | Logged out | Leave the email empty and touch the field | empty | Inline email error, Login button disabled | Error shown, button disabled | Pass | UI check |
| TC-04 | Signup with valid data | Logged out | Open `/signup`, fill all fields, submit | `Nisha Kulkarni`, `9002233445`, `secret123` | Customer created, default SAVINGS account, dashboard shown | Dashboard with 1 account at ₹0 | Pass | `../screenshots/01-signup.png` |
| TC-05 | Signup with duplicate email | Signup test user exists | POST `/api/auth/signup` with the same email | `meera.joshi@example.com` | `409` email already exists | `409 Conflict` | Pass | `postman-run.txt` |
| TC-06 | Signup with short phone | Logged out | Type `123` in phone and leave the field | `123` | Inline phone error, submit disabled | Error shown, button disabled | Pass | UI check |
| TC-07 | Protected route while logged out | Logged out | Open `/accounts` | – | Redirect to `/login` | Redirected | Pass | UI check |
| TC-08 | Login page while signed in | Signed in | Open `/login` | – | Redirect to dashboard | Redirected | Pass | UI check |
| TC-09 | Personal dashboard summary | Signed in as Aarav | Open `/dashboard` | – | Total ₹30,000.00, 2 accounts, own data only | Matches | Pass | `../screenshots/03-dashboard.png` |
| TC-10 | Deposit money | Signed in | Accounts page, amount 500, click Deposit | `500` | Balance +500, success message, history row | 25,500.00 shown, message shown | Pass | UI check; `postman-run.txt` (200) |
| TC-11 | Withdraw money | Signed in | Amount 500, click Withdraw | `500` | Balance -500, history row | 25,000.00 shown | Pass | UI check; `postman-run.txt` (200) |
| TC-12 | Withdraw more than balance | Signed in | Withdraw a large amount | `999999` | `400 Not enough balance in account ...` | Message shown | Pass | UI check; `postman-run.txt` (400) |
| TC-13 | Non-positive amount | Signed in | Deposit a negative amount | `-5` | `400 Amount must be greater than 0` | `400 Bad Request` | Pass | `postman-run.txt` |
| TC-14 | Transaction history | Deposit/withdraw done | Select an account on the accounts page | – | History rows newest first with balance after | Rows shown with timestamps | Pass | `../screenshots/04-accounts.png` |
| TC-15 | Search accounts | 2 accounts | Type `savings` in the search box | `savings` | Only SAVINGS rows remain | Filtered correctly | Pass | UI check |
| TC-16 | Close account | Temporary account exists | Click Close account, confirm | – | Account and its transactions removed, success message | Removed, `204` returned | Pass | UI check; `postman-run.txt` (204) |
| TC-17 | Cancel closing an account | Account exists | Click Close account, press Cancel | – | Nothing changes | No change | Pass | UI check |
| TC-18 | Profile pre-filled | Signed in | Open `/profile` | – | Current name, email, phone shown | Matches database | Pass | `../screenshots/05-profile.png` |
| TC-19 | Update profile | Signed in | Change the phone, save | `9876543211` | Saved, navbar unchanged, database updated | Saved, then reverted to 9876543210 | Pass | UI check; MySQL query |
| TC-20 | Invalid profile phone | Signed in | Type `123`, leave the field | `123` | Inline phone error, Save disabled | Shown, disabled | Pass | UI check |
| TC-21 | API without token | Services up | GET `/api/accounts` with no header | – | `401 Unauthorized` | `401` | Pass | `postman-run.txt` |
| TC-22 | API with invalid token | Services up | GET `/api/accounts` with a fake token | `Bearer not.a.real.token` | `401 Unauthorized` | `401` | Pass | `postman-run.txt` |
| TC-23 | Own accounts | Aarav token | GET `/api/accounts` | – | `200` with only own accounts | `200`, 2 accounts | Pass | `postman-run.txt` |
| TC-24 | Another customer's account | Aarav token | GET `/api/accounts/3` | – | `403 Forbidden` | `403` | Pass | `postman-run.txt` |
| TC-25 | Another customer's profile | Aarav token | GET `/api/customers/2` | – | `403 Forbidden` | `403` | Pass | `postman-run.txt` |
| TC-26 | Direct banking access | No token | GET `http://localhost:8083/api/accounts` | – | `401 Unauthorized` | `401` | Pass | curl check |
| TC-27 | Direct customer access | No token | GET `http://localhost:8082/api/customers/1` | – | `401 Unauthorized` | `401` | Pass | curl check |
| TC-28 | Data persists after restart | Data exists | Restart all backend services, query MySQL | – | Same rows after restart | Rows and Flyway history unchanged | Pass | MySQL query; service logs |
| TC-29 | Full workflow | Logged out | Login → deposit → open history → query MySQL | `500` | UI and database both show the new balance | Balance and history row present | Pass | `../screenshots/04-accounts.png`; MySQL |
| TC-30 | Cascade delete of transactions | Account with transactions | Close the account, query transactions | – | No orphan transaction rows | 0 orphans | Pass | MySQL query |
| TC-31 | Seed relationships | Application started | Query accounts and transactions | – | 3 accounts, 2 seed transactions linked to accounts | Matches | Pass | MySQL query |
| TC-32 | Missing record | Aarav token | GET `/api/accounts/999999` | – | `404 Not Found` | `404` | Pass | `postman-run.txt` |

## Automated backend tests

| Suite | Command | Tests | Result |
|---|---|---|---|
| customer-service | `.\mvnw.cmd test` | 1 context load + 5 `AuthServiceTest` | Pass |
| banking-service | `.\mvnw.cmd test` | 1 context load + 4 `AccountServiceTest` | Pass |
| api-gateway | `.\mvnw.cmd test` | 1 context load | Pass |
| service-registry | `.\mvnw.cmd test` | 1 context load | Pass |

Tests run on in-memory H2 with `spring.flyway.enabled=false`, so MySQL is not required.

## API collection run

```powershell
npx newman run postman/Banking-Project.postman_collection.json
```

Result: **21 requests, 0 failed, 1 assertion, ~2.5 s** (report: [`postman-run.txt`](postman-run.txt)).

Covered status codes: `200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`.
The collection signs up a test user at the start and deletes it in the final `Cleanup` request,
so repeated runs leave the sample data unchanged.

## Docker Compose run

The complete stack was also built and started from a fresh database volume with
`docker compose up --build -d`. The run used alternate host ports because the manual stack was
already using the defaults; the containers always use the standard ports internally.

| Check | Result |
|---|---|
| Images built (`backend/Dockerfile`, frontend `Dockerfile`) | 5 images |
| Containers | gateway, customer, banking, registry, frontend and mysql running; mysql healthy |
| Database bootstrap (`database/docker-init.sh`) | `customer_db` and `banking_db` created with the service users |
| Flyway on first start | 3 customers, 3 accounts |
| Service discovery | `API-GATEWAY`, `CUSTOMER-SERVICE`, `BANKING-SERVICE` registered |
| UI through the nginx container | login → `/dashboard`, "Hi, Aarav", ₹30,000.00 |
| Newman through the container gateway | 21 requests, 0 failed |
| Restart (`docker compose down` then `up -d`) | rows and Flyway history unchanged |

Evidence: [`docker-run.txt`](docker-run.txt).

## Regression after changes

| Change | Re-tests performed | Result |
|---|---|---|
| JWT auth, ownership checks, transaction history | All 4 backend test suites + UI login/accounts/deposit/close + Postman collection | Pass |
| Java packages renamed to `com.banking.*` | Clean build of all modules, all tests, services restarted, login/accounts API | Pass |
| `JWT_SECRET` made mandatory, unused page removed | Clean clone from GitHub: all tests, `npm ci`, `npm run build`, full stack started with env vars, login/accounts/UI/401 | Pass |
| Docker Compose setup (Dockerfiles, nginx proxy, configurable CORS origin) | Gateway tests, image build, fresh-volume start, UI login through nginx, Newman on the container gateway, restart persistence | Pass |

## Notes and limitations

- Frontend is covered by the manual cases above (the handbook allows this instead of
  automated UI tests).
- A request for another customer's id returns `403` before a `404`, because ownership is
  checked first. This is intentional.
- Service-outage behaviour (for example, banking-service stopped while the gateway is running)
  is not scripted. During startup the gateway returns `503` until an instance is available.
