# Database

![ER diagram](database/er-diagram.png)

Two databases are used, one per service. Tables are created by Flyway migrations in each
service, and the same DDL is provided in [`database/schema.sql`](../database/schema.sql).
Sample rows are in [`database/sample-data.sql`](../database/sample-data.sql).

## customer_db (customer-service)

### customers

| Column | Type | Notes |
|---|---|---|
| id | BIGINT | Primary key, auto increment |
| first_name | VARCHAR(50) | Not null |
| last_name | VARCHAR(50) | Not null |
| email | VARCHAR(120) | Not null, unique |
| phone | VARCHAR(15) | Not null, 10 digits |
| address | VARCHAR(255) | Optional |
| password_hash | VARCHAR(100) | BCrypt hash, nullable only for old rows |
| created_at | DATETIME(6) | Set on signup |

## banking_db (banking-service)

### accounts

| Column | Type | Notes |
|---|---|---|
| id | BIGINT | Primary key, auto increment |
| account_number | VARCHAR(20) | Not null, unique (example `ACC48219375`) |
| customer_id | BIGINT | Reference to customer_db.customers.id (no cross-database FK) |
| account_type | VARCHAR(20) | `SAVINGS` or `CURRENT` |
| balance | DECIMAL(12,2) | Not null, starts at 0 |
| created_at | DATETIME(6) | Set when the account is opened |

### transactions

| Column | Type | Notes |
|---|---|---|
| id | BIGINT | Primary key, auto increment |
| account_id | BIGINT | Not null, foreign key to accounts.id (cascade delete) |
| type | VARCHAR(20) | `DEPOSIT` or `WITHDRAW` |
| amount | DECIMAL(12,2) | Not null |
| balance_after | DECIMAL(12,2) | Balance after the operation |
| created_at | DATETIME(6) | Set when the operation happens |

## Relationships

- One customer can have many accounts (logical relationship through `customer_id`).
- One account can have many transactions (database foreign key inside banking_db).
- Deleting an account deletes its transactions through `ON DELETE CASCADE`.

Customers and accounts live in different databases, so the customer-account link is a
business reference, not a database foreign key. It is enforced by the services when an
account is created.

## Sample data

- 3 customers, all with password `password123`
- 3 accounts (two for customer 1, one for customer 2)
- 2 sample transactions for account `ACC10000001`
