package dev.khlus.ledger_service.model;

import java.time.Instant;

public class Account {

    private String id;
    private final Instant createdAt;
    private AccountStatus status;

    public Account(Instant createdAt) {
        this.createdAt = createdAt;
        this.status = AccountStatus.ACTIVE;
    }

    public void close(Instant closedAt) {
        this.status = AccountStatus.CLOSED;
    }

    public boolean isAllowedForTransaction() {
        return this.status.isAllowedForTransaction();
    }

    public boolean isClosed() {
        return AccountStatus.CLOSED == this.status;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getId() {
        return id;
    }

    // Setter is public to mimic an actual db, where id is set on db side.
    // Risks are that it can be updated manually from service
    public void setId(String id) {
        this.id = id;
    }
}
