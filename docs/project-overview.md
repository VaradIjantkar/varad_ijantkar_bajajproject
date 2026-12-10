# Project overview

## Business problem

A small bank wants a simple online service where customers can register, log in and manage
their own money without visiting a branch. The first version only needs the essentials:
personal accounts, deposits, withdrawals, transaction history and profile management.

## Objectives

- Let a customer sign up and log in securely.
- Show a personal dashboard with accounts and balances.
- Allow deposit and withdrawal with a visible transaction history.
- Let a customer edit their profile and close an account.
- Keep customer data and banking data in separate service-owned databases.
- Provide a clean, understandable codebase that can be explained in a demo.

## Scope

In scope:

- Customer registration and login using JWT.
- Customer profile read/update.
- Account list, deposit, withdraw, transaction history and account closure.
- Validation, error handling and a personal Angular UI.

Out of scope:

- Real payments, cards, loans, interest calculation.
- Admin back office, roles and user management.
- Refresh tokens, password reset and email verification.
- Deployment, HTTPS and production hardening.

## Actors

| Actor | Description |
|---|---|
| Customer | Signs up, logs in and manages their own accounts |
| Reviewer / instructor | Runs the app, tests the API and checks documentation |

## Functional requirements

1. A visitor can create an account with first name, last name, email, phone and password.
2. Email must be unique and the phone must be 10 digits.
3. A customer can log in with email and password and receives a JWT.
4. A logged-in customer sees only their own accounts and profile.
5. A new signup automatically gets one SAVINGS account with zero balance.
6. A customer can deposit and withdraw from their own accounts.
7. Every deposit and withdrawal appears in the transaction history.
8. A customer can close an account after confirmation.
9. A customer can update their profile details.
10. Invalid input is rejected with a readable error message.

## Non-functional requirements

- Layered design: controller -> service -> repository -> database.
- DTOs instead of exposing persistence entities.
- Consistent JSON error format.
- Password hashes are never returned by the API.
- Service-owned schemas, no cross-service table access.
- The app must run locally on Windows with MySQL, Maven and Node.

## Assumptions

- The bank trusts the registration form; there is no KYC process.
- Deposits are simulated and do not come from an external payment system.
- The JWT signing secret is shared by customer-service and the gateway (same deployment).

## Limitations

- No refresh token; the token expires after 24 hours.
- No admin role.
- No pagination on transaction history.
- Amount validation is simple (positive amounts only).
