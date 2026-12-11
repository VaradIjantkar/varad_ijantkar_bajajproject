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
