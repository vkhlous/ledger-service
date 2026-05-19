package dev.khlus.ledger_service.web.dto;

import java.util.List;

public record TransactionsResponse(List<TransactionResponse> transactions) {
}
