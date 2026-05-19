# Ledger Service

A simple REST API for managing bank accounts and transactions. Data is stored in-memory — no database setup required.

## Prerequisites

- Java 21
- Maven 3.6+

## Running the app

```bash
git clone <repo-url>
cd ledger-service
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.

## API docs (Swagger UI)

```
http://localhost:8080/swagger-ui/index.html
```

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/accounts` | Create a new account |
| `POST` | `/accounts/{id}/close` | Close an account (balance must be zero) |
| `POST` | `/accounts/{id}/transactions` | Deposit or withdraw |
| `GET` | `/accounts/{id}/balance` | Get current balance |
| `GET` | `/accounts/{id}/transactions` | Get transaction history |

## Test cases

Refer to test-curls.md

## Assumptions

### Accounts
- The ledger manages multiple independent accounts.
- An account is created in `ACTIVE` status. The only other status is `CLOSED` — there is no suspended or frozen state.
- A closed account cannot be reopened.
- An account can only be closed if its balance is exactly zero.
- Transactions are not allowed on a closed account.

### Transactions
- A deposit is recorded as a positive amount; a withdrawal as a negative amount.
- The balance is computed from the sum of all transactions — it is never stored directly.
- Transactions are immutable once recorded.
- Overdrafts are not allowed — a withdrawal that would push the balance below zero is rejected.
- Transaction amount must be a non-zero value with at most 2 decimal places and at most 15 integer digits.

### Currency
- All amounts are in EUR. No currency field is stored or validated.

### Technical
- All data is stored in-memory and does not survive a restart.
- Account and transaction IDs are UUID v4, generated server-side.
- Timestamps use UTC (`Instant`).
- No authentication, authorisation, logging, or monitoring is implemented.
- No thread safety — concurrent requests are not supported.

## Error response format

```json
{
  "errorCode": "ACCOUNT_NOT_FOUND",
  "message": "Account not found",
  "accountId": "..."
}
```