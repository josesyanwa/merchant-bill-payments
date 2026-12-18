# Merchant Bill Payments

## Solution overview

- Java 17 and Spring Boot 4.2.0, with PostgreSQL database `billpay_db`.
- Runs on port `8082`.
- Account registration supports `CUSTOMER` and `MERCHANT` account types.
- Bill payments use `@Transactional`: the customer is debited by the bill amount plus a KES 30.00 fee, the merchant receives the bill amount, and the fee goes to `BANK-FEE`.
- Each completed payment receives a unique `BILL-<8-character code>` reference.
- Mini-statements show the account balance and latest five transactions.
- Request DTO validation and logging are enabled, with a `GlobalExceptionHandler` for validation, not-found, and business-rule errors.

## How to run

1. Start PostgreSQL and create the database:

   ```sql
   CREATE DATABASE billpay_db;
   ```

2. Configure `src/main/resources/application.properties`:

   ```properties
   server.port=8082
   spring.datasource.url=jdbc:postgresql://localhost:5432/billpay_db
   spring.datasource.username=postgres
   spring.datasource.password=<your-postgres-password>
   spring.jpa.hibernate.ddl-auto=update

   app.fee.account-number=BANK-FEE
   app.fee.amount=30.00
   ```

3. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

The `BANK-FEE` account is created automatically when the application starts.

## APIs

### Register an account

`POST /api/accounts`

```json
{
  "accountNumber": "CUST-001",
  "name": "Test Customer",
  "accountType": "CUSTOMER",
  "openingBalance": 500.00
}
```

Use `accountType: "MERCHANT"` and the same fields to register `KPLC-01`.

### Pay a bill

`POST /api/payments/bill`

```json
{
  "customerAccount": "CUST-001",
  "merchantAccount": "KPLC-01",
  "amount": 200.00
}
```

The response contains `reference`, `customerAccount`, `merchantAccount`, `billAmount`, `feeAmount`, `totalDebited`, `status`, and `timestamp`.

### Get a mini-statement

`GET /api/accounts/{accountNumber}/mini-statement`

Returns `accountNumber`, `customerName`, `rawBalance`, `formattedBalance`, and `lastFiveTransactions`.

## How to test

Register both accounts, then pay and inspect:

```bash
curl -X POST http://localhost:8082/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"CUST-001","name":"Test Customer","accountType":"CUSTOMER","openingBalance":500.00}'

curl -X POST http://localhost:8082/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"KPLC-01","name":"KPLC","accountType":"MERCHANT","openingBalance":0.00}'

curl -X POST http://localhost:8082/api/payments/bill \
  -H "Content-Type: application/json" \
  -d '{"customerAccount":"CUST-001","merchantAccount":"KPLC-01","amount":200.00}'

curl http://localhost:8082/api/accounts/CUST-001/mini-statement
```

After the KES 200.00 payment, the customer should have KES 270.00, and the merchant should have KES 200.00. Test insufficient balance with a larger amount, for example 1000.00; it should return HTTP `400`.

One database check:

```sql
SELECT account_number, balance FROM accounts
WHERE account_number IN ('CUST-001', 'KPLC-01', 'BANK-FEE');
```
