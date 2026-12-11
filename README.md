# Simple Banking App

A small full-stack banking application built with Spring Boot microservices, MySQL and Angular.
A customer can sign up, log in, see a personal dashboard, deposit or withdraw money, look at
transaction history, edit their profile and close an account.

## Features

- Signup and login with JWT authentication (BCrypt password hashing)
- Personal dashboard with total balance and account summary
- Deposit and withdraw money, with a transaction history for every account
- Search accounts by number or type
- Edit profile details
- Close an existing account
- Bean Validation on the backend and inline validation in Angular forms
- Central JSON error handling with meaningful status codes
- Two independent databases, one per microservice (owned schemas, no shared tables)
- Eureka service discovery and an API gateway

## Technology stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA, Bean Validation |
| Microservices | Spring Cloud 2026.0.0, Netflix Eureka, Spring Cloud Gateway, Spring Security (JWT resource server), JJWT 0.12.6 |
| Database | MySQL 8.4, Flyway migrations |
| Frontend | Angular 22, TypeScript, Angular Router, HttpClient, signals |
| Build | Maven wrapper (`mvnw.cmd` on Windows) |

## Architecture

![Architecture diagram](docs/architecture/architecture-diagram.png)

| Component | Port | Responsibility |
|---|---|---|
| service-registry | 8761 | Eureka service discovery |
| api-gateway | 8080 | Single entry point, validates JWT, routes to services |
| customer-service | 8082 | Customer profiles, signup and login (issues JWT) |
| banking-service | 8083 | Accounts, deposits, withdrawals, transaction history |
| banking-client | 4200 | Angular frontend |

Each business service owns its database:

- `customer_db` — `customers`
- `banking_db` — `accounts`, `transactions`

See [docs/architecture.md](docs/architecture.md) for the full component description.

## Prerequisites

- JDK 21
- MySQL 8.4 running on `localhost:3306`
- Node.js 20+ and npm
- (Optional) Docker Desktop for the container setup
- (Optional) Postman for the API collection

## Database setup

Flyway creates the tables and sample data automatically when the services start, but the
databases and database users must exist first. Run the scripts once:

```sql
-- see database/schema.sql for the full version
CREATE DATABASE IF NOT EXISTS customer_db;
CREATE DATABASE IF NOT EXISTS banking_db;
```

Create the users and set the passwords as environment variables (the application reads
`BANKING_SERVICE_PASSWORD` and `CUSTOMER_SERVICE_PASSWORD`):

```sql
CREATE USER IF NOT EXISTS 'customer_service'@'localhost' IDENTIFIED BY '<customer-password>';
CREATE USER IF NOT EXISTS 'banking_service'@'localhost' IDENTIFIED BY '<banking-password>';
GRANT ALL PRIVILEGES ON customer_db.* TO 'customer_service'@'localhost';
GRANT ALL PRIVILEGES ON banking_db.* TO 'banking_service'@'localhost';
FLUSH PRIVILEGES;
```

```powershell
$env:CUSTOMER_SERVICE_PASSWORD = "<customer-password>"
$env:BANKING_SERVICE_PASSWORD = "<banking-password>"
$env:JWT_SECRET = "replace-with-a-long-random-secret"
```

`JWT_SECRET` is required by customer-service, banking-service and api-gateway, and it must be
the same value in all three. No signing secret is committed to the repository; see
`.env.example` for the placeholders.

## Build and run (startup order)

Open one terminal per component.

```powershell
# 1. Service registry
cd backend/service-registry
.\mvnw.cmd spring-boot:run

# 2. Customer service (wait until it is UP)
cd backend/customer-service
.\mvnw.cmd spring-boot:run

# 3. Banking service
cd backend/banking-service
.\mvnw.cmd spring-boot:run

# 4. API gateway
cd backend/api-gateway
.\mvnw.cmd spring-boot:run

# 5. Angular frontend
cd frontend/banking-client
npm install
npm start
```

Then open <http://localhost:4200>.

## Run with Docker Compose (optional)

The whole stack can also run in containers. Docker Compose starts MySQL, the four Spring Boot
services and the Angular app, and the frontend container proxies `/api` to the gateway, so the
browser only needs one URL.

```powershell
Copy-Item .env.example .env      # fill in your own values once
docker compose up --build -d     # first build takes a few minutes
docker compose ps                # wait until every service is running
```

Open <http://localhost:4200> and log in with the sample accounts below.

Useful commands:

```powershell
docker compose logs -f customer-service   # follow one service
docker compose down                       # stop the stack, keep the database
docker compose down -v                    # stop and delete the database volume
```

MySQL is published on `127.0.0.1:3307` to avoid clashing with a local MySQL on 3306.
Host ports can be changed in `.env` (`MYSQL_PORT`, `GATEWAY_PORT`, ...). Flyway creates the
tables and sample data inside the container database on the first start, exactly like the
manual setup.

## Sample login

| Email | Password |
|---|---|
| aarav.sharma@example.com | password123 |
| diya.patel@example.com | password123 |
| rohan.mehta@example.com | password123 |

These are dummy accounts created by the Flyway sample data.

## URLs

- Frontend: <http://localhost:4200>
- API gateway: <http://localhost:8080>
- Eureka dashboard: <http://localhost:8761>
- Customer service health: <http://localhost:8082/actuator/health>
- Banking service health: <http://localhost:8083/actuator/health>

## API summary

All endpoints go through the gateway and (except signup/login) require
`Authorization: Bearer <token>`.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/signup` | Register a new customer, returns a JWT |
| POST | `/api/auth/login` | Log in, returns a JWT |
| GET | `/api/customers/{id}` | Read own profile |
| PUT | `/api/customers/{id}` | Update own profile |
| DELETE | `/api/customers/{id}` | Delete own profile |
| GET | `/api/accounts` | List own accounts |
| GET | `/api/accounts/{id}` | Read one own account |
| GET | `/api/accounts/customer/{customerId}` | List own accounts by customer |
| POST | `/api/accounts` | Open an account for yourself |
| POST | `/api/accounts/{id}/deposit` | Deposit money |
| POST | `/api/accounts/{id}/withdraw` | Withdraw money |
| GET | `/api/accounts/{id}/transactions` | Transaction history |
| DELETE | `/api/accounts/{id}` | Close an account |

Full request/response examples: [docs/api/api-documentation.md](docs/api/api-documentation.md).
Import `postman/Banking-Project.postman_collection.json` to try them in Postman.

## Tests

```powershell
cd backend/customer-service
.\mvnw.cmd test

cd backend/banking-service
.\mvnw.cmd test
```

Tests use an in-memory H2 database, so they do not need MySQL. Manual and API test cases with
evidence are listed in [docs/test-cases/test-cases.md](docs/test-cases/test-cases.md).

The API collection can be executed with Newman (requires the stack to be running):

```powershell
npx newman run postman/Banking-Project.postman_collection.json
```

## Project structure

```
backend/
  api-gateway/        Spring Cloud Gateway, JWT validation, CORS
  service-registry/   Eureka server
  customer-service/   customers, auth, JWT issuing
  banking-service/    accounts and transactions
frontend/
  banking-client/     Angular 22 application
database/
  schema.sql          database and table creation
  sample-data.sql     sample customers, accounts and transactions
  docker-init.sh      creates the databases and users in the MySQL container
docs/                 architecture, database, API, execution and testing documents
postman/              Postman collection
docker-compose.yml    optional container setup for the whole stack
```

## Screenshots

| Screen | Image |
|---|---|
| Signup | [01-signup.png](docs/screenshots/01-signup.png) |
| Login | [02-login.png](docs/screenshots/02-login.png) |
| Dashboard | [03-dashboard.png](docs/screenshots/03-dashboard.png) |
| My accounts + transactions | [04-accounts.png](docs/screenshots/04-accounts.png) |
| Profile | [05-profile.png](docs/screenshots/05-profile.png) |

## Known limitations

- JWT is stored in `localStorage` and the access token lasts 24 hours; there is no refresh token.
- There is no admin role; a logged in customer can only access their own data.
- Deposits and withdrawals do not use a real payment provider; they only change the local balance.
- The project does not use HTTPS locally.
