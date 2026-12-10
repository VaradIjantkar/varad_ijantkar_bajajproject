# API documentation

Base URL for all requests: `http://localhost:8080`

All endpoints except `/api/auth/**` require:

```
Authorization: Bearer <token>
```

The token is returned by signup and login. A customer can only access their own data;
other resources return `403 Forbidden`.

Errors always look like this:

```json
{
  "timestamp": "2026-12-11T00:14:03.273475",
  "status": 400,
  "message": "Amount must be greater than 0"
}
```

## Authentication

### POST /api/auth/signup

Creates a customer and returns a JWT.

Request:

```json
{
  "firstName": "Meera",
  "lastName": "Joshi",
  "email": "meera.joshi@example.com",
  "phone": "9876501234",
  "address": "Nashik",
  "password": "secret123"
}
```

Response `201 Created`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "customer": {
    "id": 4,
    "firstName": "Meera",
    "lastName": "Joshi",
    "email": "meera.joshi@example.com",
    "phone": "9876501234",
    "address": "Nashik"
  }
}
```

Errors: `400` invalid input, `409` email already used.

### POST /api/auth/login

Request:

```json
{ "email": "aarav.sharma@example.com", "password": "password123" }
```

Response `200 OK`: same body as signup.

Errors: `400` invalid input, `401` wrong email or password.

## Customer profile

### GET /api/customers/{id}

Reads the logged-in customer's profile. `{id}` must be the customer id in the token.

Response `200 OK`:

```json
{
  "id": 1,
  "firstName": "Aarav",
  "lastName": "Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543210",
  "address": "Mumbai"
}
```

Errors: `403` other customer, `404` not found.

### PUT /api/customers/{id}

Request body uses the same fields as signup, without the password:

```json
{
  "firstName": "Aarav",
  "lastName": "Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543211",
  "address": "Mumbai"
}
```

Response `200 OK` with the updated customer.
Errors: `400` validation, `403` other customer, `404` not found, `409` email used.

### DELETE /api/customers/{id}

Deletes the logged-in customer's profile. Response `204 No Content`.

## Accounts

### GET /api/accounts

Returns the logged-in customer's accounts.

```json
[
  {
    "id": 1,
    "accountNumber": "ACC10000001",
    "customerId": 1,
    "accountType": "SAVINGS",
    "balance": 25000.00,
    "createdAt": "2026-12-10T23:18:34.413423"
  }
]
```

### GET /api/accounts/{id}

One account. Errors: `403` not the owner, `404` not found.

### GET /api/accounts/customer/{customerId}

All accounts of the logged-in customer. `{customerId}` must match the token.

### POST /api/accounts

Opens an account. `customerId` must match the token.

```json
{ "customerId": 1, "accountType": "SAVINGS", "initialDeposit": 500.00 }
```

Response `201 Created` with the new account.

Errors: `400` invalid type or negative deposit, `403` other customer, `404` customer not found.

### POST /api/accounts/{id}/deposit

```json
{ "amount": 500.00 }
```

Returns the updated account:
`200 OK` with the new balance. Errors: `400` amount not positive, `403`, `404`.

### POST /api/accounts/{id}/withdraw

Same body as deposit. Errors: `400` amount not positive or not enough balance,
`403` not the owner, `404` not found.

### GET /api/accounts/{id}/transactions

Returns the history of one account, newest first.

```json
[
  {
    "id": 2,
    "type": "WITHDRAW",
    "amount": 500.00,
    "balanceAfter": 25000.00,
    "createdAt": "2026-12-11T00:14:03.273475"
  }
]
```

### DELETE /api/accounts/{id}

Closes an account and its transactions. Response `204 No Content`.

## Health checks

- Gateway: `GET http://localhost:8080/actuator/health`
- Customer service: `GET http://localhost:8082/actuator/health`
- Banking service: `GET http://localhost:8083/actuator/health`

A ready-to-import Postman collection is in
[`postman/Banking-Project.postman_collection.json`](../postman/Banking-Project.postman_collection.json).
