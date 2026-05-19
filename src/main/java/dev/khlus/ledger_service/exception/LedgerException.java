package dev.khlus.ledger_service.exception;

public class LedgerException extends Exception {

    private final ErrorCode errorCode;
    private final String accountId;

    public LedgerException(ErrorCode errorCode, String accountId) {
        this.errorCode = errorCode;
        this.accountId = accountId;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getAccountId() {
        return accountId;
    }
}