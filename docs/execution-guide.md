# Execution guide

Exact steps to run the project on Windows. Commands assume PowerShell and that the repository
root is the current folder.

## 1. Check the prerequisites

```powershell
java -version          # 21
node -v                # 20 or newer
npm -v
mysql --version        # 8.x
```

MySQL must be running on `localhost:3306`.

## 2. Create the databases and users

Open a MySQL shell:

```powershell
mysql -u root -p
```

Run:

```sql
CREATE DATABASE IF NOT EXISTS customer_db;
CREATE DATABASE IF NOT EXISTS banking_db;

CREATE USER IF NOT EXISTS 'customer_service'@'localhost' IDENTIFIED BY 'customer-pass';
CREATE USER IF NOT EXISTS 'banking_service'@'localhost' IDENTIFIED BY 'banking-pass';

GRANT ALL PRIVILEGES ON customer_db.* TO 'customer_service'@'localhost';
GRANT ALL PRIVILEGES ON banking_db.* TO 'banking_service'@'localhost';
FLUSH PRIVILEGES;
```

Tables and sample data are created automatically by Flyway when the services start.
If you prefer to run them manually, use `database/schema.sql` and `database/sample-data.sql`.

## 3. Set environment variables

The services read the database passwords from environment variables. `JWT_SECRET` is required
by customer-service, banking-service and api-gateway and must be identical in all three.
Placeholders are listed in `.env.example` at the repository root.

```powershell
$env:CUSTOMER_SERVICE_PASSWORD = "customer-pass"
$env:BANKING_SERVICE_PASSWORD = "banking-pass"
$env:JWT_SECRET = "a-long-random-secret-at-least-32-characters"
```

If `JWT_SECRET` is not set, the services fail at startup with
`Could not resolve placeholder 'JWT_SECRET'`.

## 4. Start the components in order

Open a separate terminal for each command.

```powershell
cd backend/service-registry
.\mvnw.cmd spring-boot:run
```

Wait until the log says `Started ServiceRegistryApplication` and
<http://localhost:8761> opens.

```powershell
cd backend/customer-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd backend/banking-service
.\mvnw.cmd spring-boot:run
```

```powershell
cd backend/api-gateway
.\mvnw.cmd spring-boot:run
```

```powershell
cd frontend/banking-client
npm install
npm start
```

## 5. Verify

```powershell
# all services registered
curl http://localhost:8761/eureka/apps

# health checks
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health

# public gateway probe (no token needed)
curl http://localhost:8080/api/test/customer

# login and use the token
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"aarav.sharma@example.com\",\"password\":\"password123\"}"
```

Then open <http://localhost:4200> and log in with:

```
aarav.sharma@example.com / password123
```

Expected checks:

- Dashboard shows ₹30,000.00 across 2 accounts.
- Deposit 500 → balance and history update.
- Withdraw 200 → balance and history update.
- Profile opens with the existing values.
- Logout returns to the login page; `/dashboard` is not reachable while signed out.

## 6. Run the backend tests

```powershell
cd backend/customer-service
.\mvnw.cmd test
```

```powershell
cd backend/banking-service
.\mvnw.cmd test
```

Tests use H2 in memory, so MySQL is not required for them.

## 7. Stop everything

Press `Ctrl + C` in each terminal, or stop the Java processes you started. In PowerShell:

```powershell
Get-Process java | Where-Object { $_.Path -like "*jdk-21*" } | Stop-Process
```

Stop the Angular dev server with `Ctrl + C`.

## 8. Run everything with Docker Compose (optional)

This is an alternative to sections 1–7. Docker starts MySQL 8.4, the four Spring Boot services
and the Angular app, all in one command. Java, Maven, Node and MySQL do not need to be installed
on the host.

1. Copy the environment file once and set your own values:

```powershell
Copy-Item .env.example .env
```

`.env` is ignored by Git. Change at least `JWT_SECRET`, `MYSQL_ROOT_PASSWORD`,
`CUSTOMER_SERVICE_PASSWORD` and `BANKING_SERVICE_PASSWORD`.

2. Build and start, then wait for the services:

```powershell
docker compose up --build -d
docker compose ps
```

The first build downloads Maven and npm dependencies, so it takes a few minutes. The stack is
ready when `api-gateway`, `customer-service`, `banking-service` and `frontend` are running and
`http://localhost:8761/eureka/apps` lists the services.

3. Open <http://localhost:4200> and log in with `aarav.sharma@example.com` / `password123`.

The same checks as section 5 apply. MySQL is published on `127.0.0.1:3307` so it does not clash
with a local MySQL on 3306. Inside the containers the applications use `mysql:3306`,
`service-registry:8761` and `customer-service:8082`; `docker-init.sh` creates both databases and
the two service users, and Flyway creates the tables and sample data.

4. Stop the stack:

```powershell
docker compose down        # stop everything, keep the database volume
docker compose down -v     # stop everything and delete the database volume
```

Use `docker compose logs -f <service>` to watch a single service, for example
`docker compose logs -f customer-service`.

## Troubleshooting

| Problem | Fix |
|---|---|
| `Communications link failure` | MySQL is not running or the port is not 3306 |
| `Access denied for user` | Database user/password missing; check the environment variables |
| `JWT signature does not match` | `JWT_SECRET` differs between customer-service, banking-service and gateway |
| `Could not resolve placeholder 'JWT_SECRET'` | Export `JWT_SECRET` before starting the services |
| 401 on every API call | Log in again and send `Authorization: Bearer <token>` |
| Port already in use | Stop the old process or change `server.port` |
| Gateway returns 503 | The target service is still starting; wait a few seconds and retry |
| `docker compose` says a port is already allocated | Change the matching host port in `.env` (`GATEWAY_PORT`, `FRONTEND_PORT`, ...) |
| Docker stack starts with an empty database | Run `docker compose down -v` once; `docker-init.sh` only runs on a fresh volume |
| Docker build fails at `npm ci` | Delete `frontend/banking-client/package-lock.json` only if you changed dependencies, then rebuild |
