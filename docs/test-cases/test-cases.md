# Test cases

Manual test cases executed against the running application. Backend unit tests are in
`backend/*/src/test/java` and run with `mvnw test`.

Test user: `aarav.sharma@example.com` / `password123` (accounts ACC10000001 and ACC10000002).

## Authentication

| ID | Scenario | Steps | Expected | Actual | Result |
|---|---|---|---|---|---|
| TC-01 | Login with valid credentials | Open `/login`, enter the test user, click Login | Redirect to dashboard, navbar shows "Hi, Aarav" | Redirected, name shown | Pass |
| TC-02 | Login with wrong password | Enter valid email and wrong password | 401 with "Invalid email or password" message on the page | Message shown, no redirect | Pass |
| TC-03 | Login validation | Leave email empty and touch the field | Inline "Enter a valid email address" and disabled Login button | Message shown, button disabled | Pass |
| TC-04 | Signup with valid data | Open `/signup`, fill all fields, submit | Account created, dashboard opens with one SAVINGS account | Dashboard opened, account created | Pass |
| TC-05 | Signup with duplicate email | Sign up again with an existing email | "A customer with email ... already exists" (409) | Message shown | Pass |
| TC-06 | Signup with short phone | Type a 3 digit phone and leave the field | "Phone number must be 10 digits." | Message shown, submit disabled | Pass |
| TC-07 | Protected routes | Log out, then open `/accounts` | Redirect to `/login` | Redirected | Pass |
| TC-08 | Open login while signed in | Log in, then open `/login` | Redirect to dashboard | Redirected | Pass |

## Dashboard and accounts

| ID | Scenario | Steps | Expected | Actual | Result |
|---|---|---|---|---|---|
| TC-09 | Dashboard summary | Log in as the test user | Total ₹30,000.00, 2 accounts, both shown | Matches | Pass |
| TC-10 | Deposit money | Accounts page, amount 500, click Deposit | Balance increases by 500, success message | Balance 25,500.00, message shown | Pass |
| TC-11 | Withdraw money | Amount 500, click Withdraw | Balance decreases by 500 | Balance back to 25,000.00 | Pass |
| TC-12 | Withdraw more than balance | Withdraw 999999 | "Not enough balance in account ..." (400) | Message shown | Pass |
| TC-13 | Non-positive amount | Deposit 0 or -5 | "Amount must be greater than 0" (400) | Message shown | Pass |
| TC-14 | Transaction history | Deposit then open the account | New history rows with type, amount and balance after | Rows shown, newest first | Pass |
| TC-15 | Search accounts | Type "savings" in the search box | Only SAVINGS accounts remain in the table | Filtered correctly | Pass |
| TC-16 | Close account | Create an extra account, click Close account, confirm | Account removed from table and database | Removed, success message | Pass |
| TC-17 | Close account cancelled | Click Close account, press Cancel | Nothing changes | No change | Pass |

## Profile

| ID | Scenario | Steps | Expected | Actual | Result |
|---|---|---|---|---|---|
| TC-18 | Profile pre-filled | Open Profile | Current name, email and phone shown | Matches database | Pass |
| TC-19 | Update profile | Change the phone, save, reopen Profile | New phone saved, navbar still correct | Saved and shown | Pass |
| TC-20 | Invalid profile phone | Enter "123" and leave the field | Inline phone error, Save disabled | Message shown, disabled | Pass |

## Security (API)

| ID | Scenario | Steps | Expected | Actual | Result |
|---|---|---|---|---|---|
| TC-21 | No token | `GET /api/accounts` without a token | 401 | 401 | Pass |
| TC-22 | Invalid token | Send `Bearer not.a.real.token` | 401 | 401 | Pass |
| TC-23 | Own account | `GET /api/accounts` with a token | 200 and only own accounts | 200 | Pass |
| TC-24 | Another customer's account | `GET /api/accounts/3` with Aarav's token | 403 | 403 "You are not allowed to access this account" | Pass |
| TC-25 | Another customer's profile | `GET /api/customers/2` with Aarav's token | 403 | 403 "You are not allowed to access this customer" | Pass |
| TC-26 | Direct service access | `GET http://localhost:8083/api/accounts` without a token | 401 | 401 | Pass |
| TC-27 | Direct customer access | `GET http://localhost:8082/api/customers/1` without a token | 401 | 401 | Pass |

## Automated tests

| Suite | Tests | Result |
|---|---|---|
| `customer-service` (`mvnw test`) | context load + 5 AuthService unit tests | Pass |
| `banking-service` (`mvnw test`) | context load + 4 AccountService unit tests | Pass |
| `api-gateway` (`mvnw test`) | context load | Pass |
| `service-registry` (`mvnw test`) | context load | Pass |
