package dev.khlus.ledger_service.repository;

import dev.khlus.ledger_service.model.Transaction;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TransactionRepository {

    private final Map<String, List<Transaction>> transactionsByAccountId = new LinkedHashMap<>();

    public Transaction store(Transaction transaction) {
        String id = UUID.randomUUID().toString();
        transaction.setId(id);
        transactionsByAccountId
                .computeIfAbsent(transaction.getAccountId(), accId -> new ArrayList<>())
                .add(transaction);
        return transaction;
    }

    public Optional<List<Transaction>> loadTransactionsByAccountId(String accountId) {
        return Optional.ofNullable(transactionsByAccountId.get(accountId));
    }
}
