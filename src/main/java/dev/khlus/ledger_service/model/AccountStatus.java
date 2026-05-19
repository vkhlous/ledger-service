package dev.khlus.ledger_service.model;

public enum AccountStatus {
    ACTIVE(true),
    CLOSED(false);

    private final boolean isAllowedForTransaction;

    AccountStatus(boolean isAllowedForTransaction) {
        this.isAllowedForTransaction = isAllowedForTransaction;
    }

    public boolean isAllowedForTransaction() {
        return isAllowedForTransaction;
    }
}
