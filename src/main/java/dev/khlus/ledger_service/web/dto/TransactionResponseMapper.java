package dev.khlus.ledger_service.web.dto;

import dev.khlus.ledger_service.model.Transaction;

import java.util.List;

public final class TransactionResponseMapper {
    private TransactionResponseMapper() {
    }

    public static TransactionResponse map(Transaction transaction) {
        return new TransactionResponse(transaction.getId(),
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getBookedAt());
    }

    public static TransactionsResponse map(List<Transaction> transactions) {
        List<TransactionResponse> transactionResponses = transactions
                .stream()
                .map(TransactionResponseMapper::map)
                .toList();
        return new TransactionsResponse(transactionResponses);
    }
}
