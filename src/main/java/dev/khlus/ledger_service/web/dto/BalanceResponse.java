package dev.khlus.ledger_service.web.dto;

import java.math.BigDecimal;

public record BalanceResponse(String accountId, BigDecimal balance) {
}
