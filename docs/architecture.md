# Architecture

![Architecture diagram](architecture/architecture-diagram.png)

## Components

| Component | Port | Responsibility |
|---|---|---|
| Angular client | 4200 | Login, dashboard, accounts and profile screens |
| API gateway | 8080 | Single entry point, JWT validation, routing, CORS |
| customer-service | 8082 | Customers, signup/login, JWT creation |
| banking-service | 8083 | Accounts, deposits, withdrawals, transaction history |
| service-registry | 8761 | Eureka registration and discovery |
| customer_db | 3306 | Owned by customer-service |
| banking_db | 3306 | Owned by banking-service |

## Request flow

1. The Angular app calls the gateway on port 8080 (`/api/...`).
2. The gateway validates the JWT (except `/api/auth/**`) and routes the request to the
   correct service through Eureka (`lb://CUSTOMER-SERVICE`, `lb://BANKING-SERVICE`).
3. The business service validates the token again, checks that the `customerId` claim
   matches the requested data, and works with its own MySQL database.
4. Responses are returned as JSON; errors use a small `{ timestamp, status, message }` body.

## Service-to-service communication

When an account is opened, banking-service calls customer-service over REST
(`GET /api/customers/{id}`) and forwards the caller's JWT. This is the only direct
service-to-service call. The frontend never calls a business service directly.

## Security design

- Passwords are hashed with BCrypt.
- Login returns an HS256 JWT signed with a shared secret (`JWT_SECRET`).
- The signing secret is never committed; every service reads it from the environment.
- The token contains `sub` (email), `customerId` and an expiry (24 hours).
- The gateway validates the signature and expiry for all `/api/**` routes except auth.
- customer-service and banking-service also validate the token, so direct access to
  ports 8082/8083 is still protected.
- Ownership checks compare the `customerId` claim with the requested resource and return
  403 when they differ.

## Design decisions

- Two business services instead of one, so customer data and money data stay separated.
- Cross-service reference by `customer_id` instead of a database foreign key across schemas.
- Transaction history is stored in the same service that owns the balance, avoiding
  distributed transactions.
- Flyway owns the schema; Hibernate runs with `ddl-auto=validate`.
- Simple manual DTO mapping and explicit getters/setters, to keep the code readable.

## Dependencies

- customer-service -> customer_db, Eureka
- banking-service -> banking_db, customer-service (REST), Eureka
- api-gateway -> both services through Eureka
- Angular -> api-gateway

## Running with containers

`docker-compose.yml` maps the same architecture onto one Docker network. Container names replace
`localhost`: services reach MySQL at `mysql:3306` and Eureka at `service-registry:8761`, and
banking-service calls `customer-service:8082`. The frontend is served by nginx, which forwards
`/api` to `api-gateway:8080`, so the browser only talks to the frontend port. MySQL is published
on host port 3307 by default to avoid a clash with an existing local MySQL on 3306.
