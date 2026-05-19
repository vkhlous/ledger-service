package dev.khlus.ledger_service.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    ACCOUNT_NOT_ACTIVE(HttpStatus.CONFLICT, "Account is not active for transactions"),
    ACCOUNT_BALANCE_NOT_ZERO(HttpStatus.CONFLICT, "Account balance must be zero before closing"),
    INSUFFICIENT_BALANCE(HttpStatus.CONFLICT, "Insufficient balance for this transaction"),
    ACCOUNT_ALREADY_CLOSED(HttpStatus.CONFLICT, "Account is already closed"),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "Account not found"),
    ARGUMENT_NOT_VALID(HttpStatus.BAD_REQUEST, "Invalid request argument");

    private final HttpStatus httpStatus;
    private final String description;

    ErrorCode(HttpStatus httpStatus, String description) {
        this.httpStatus = httpStatus;
        this.description = description;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public String getDescription() {
        return description;
    }
}