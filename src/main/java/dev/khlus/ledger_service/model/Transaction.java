package dev.khlus.ledger_service.model;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {
    private String id;
    private final String accountId;
    private final BigDecimal amount;
    private final Instant bookedAt;

    public Transaction(Instant bookedAt, BigDecimal amount, String accountId) {
        this.bookedAt = bookedAt;
        this.amount = amount;
        this.accountId = accountId;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Instant getBookedAt() {
        return bookedAt;
    }
}
