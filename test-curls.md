# Test Curls

Run these. After step 1, copy the `id` from the response and replace `ACCOUNT_ID` in all following commands.
---

## Happy Path

### 1. Create account
```
curl -i -X POST http://localhost:8080/accounts
```
> Copy the `id` from the response. Use it as ACCOUNT_ID below.

### 2. Credit EUR500
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"500.00\"}"
```

### 3. Credit EUR200
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"200.00\"}"
```

### 4. Get balance (expect 700.00)
```
curl -i http://localhost:8080/accounts/ACCOUNT_ID/balance
```

### 5. Debit EUR300
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"-300.00\"}"
```

### 6. Get balance (expect 400.00)
```
curl -i http://localhost:8080/accounts/ACCOUNT_ID/balance
```

### 7. Get transaction history
```
curl -i http://localhost:8080/accounts/ACCOUNT_ID/transactions
```

### 8. Debit EUR400 (bring balance to zero)
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"-400.00\"}"
```

### 9. Get balance (expect 0.00)
```
curl -i http://localhost:8080/accounts/ACCOUNT_ID/balance
```

### 10. Close account (expect 204)
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/close
```

---

## Error Cases

### 404 - Account not found
```
curl -i http://localhost:8080/accounts/00000000-0000-0000-0000-000000000000/balance
```
```
curl -i -X POST http://localhost:8080/accounts/00000000-0000-0000-0000-000000000000/transactions -H "Content-Type: application/json" -d "{\"amount\":\"50.00\"}"
```
```
curl -i -X POST http://localhost:8080/accounts/00000000-0000-0000-0000-000000000000/close
```

### 400 - Invalid UUID format in path
```
curl -i http://localhost:8080/accounts/not-a-valid-uuid/balance
```

### 400 - Zero amount
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"0\"}"
```

### 400 - Missing amount field
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{}"
```

### 400 - Too many decimal places (max 2)
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"10.999\"}"
```

### 409 - Insufficient balance
First create a fresh account and credit EUR50, then try to debit EUR100:
```
curl -i -X POST http://localhost:8080/accounts
```
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID2/transactions -H "Content-Type: application/json" -d "{\"amount\":\"50.00\"}"
```
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID2/transactions -H "Content-Type: application/json" -d "{\"amount\":\"-100.00\"}"
```

### 409 - Close account with non-zero balance
Using ACCOUNT_ID2 from above (still has EUR50):
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID2/close
```

### 409 - Close already-closed account
Using ACCOUNT_ID from happy path (already closed in step 10):
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/close
```

### 409 - Transaction on closed account
Using ACCOUNT_ID from happy path (already closed in step 10):
```
curl -i -X POST http://localhost:8080/accounts/ACCOUNT_ID/transactions -H "Content-Type: application/json" -d "{\"amount\":\"100.00\"}"
```
