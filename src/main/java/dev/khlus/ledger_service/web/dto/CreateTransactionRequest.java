package dev.khlus.ledger_service.web.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotNull(message = "Amount must not be null")
        @Digits(integer = 15, fraction = 2)
        BigDecimal amount
) {
    @AssertTrue(message = "Amount must not be zero")
    public boolean isAmountNotZero() {
        return amount == null || amount.compareTo(BigDecimal.ZERO) != 0;
    }
}
