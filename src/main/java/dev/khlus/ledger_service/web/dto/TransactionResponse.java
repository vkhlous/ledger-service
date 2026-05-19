package dev.khlus.ledger_service.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(String id, String accountId, BigDecimal amount, Instant bookedAt) {
}
