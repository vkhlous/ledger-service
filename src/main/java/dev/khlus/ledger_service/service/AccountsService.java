package dev.khlus.ledger_service.service;

import dev.khlus.ledger_service.exception.ErrorCode;
import dev.khlus.ledger_service.exception.LedgerException;
import dev.khlus.ledger_service.model.Account;
import dev.khlus.ledger_service.model.Transaction;
import dev.khlus.ledger_service.repository.AccountsRepository;
import dev.khlus.ledger_service.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Service
public class AccountsService {

    private final AccountsRepository accountsRepository;
    private final TransactionRepository transactionRepository;

    public AccountsService(AccountsRepository accountsRepository, TransactionRepository transactionRepository) {
        this.accountsRepository = accountsRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account createAccount() {
        Account account = new Account(Instant.now());
        return accountsRepository.store(account);
    }

    public void closeAccount(String id) throws LedgerException {
        Account account = accountsRepository.loadById(id)
                .orElseThrow(() -> new LedgerException(ErrorCode.ACCOUNT_NOT_FOUND, id));

        if (account.isClosed()) {
            throw new LedgerException(ErrorCode.ACCOUNT_ALREADY_CLOSED, id);
        }

        BigDecimal balance = calculateBalance(transactionRepository.loadTransactionsByAccountId(id).orElse(Collections.emptyList()));
        if (balance.compareTo(BigDecimal.ZERO) == 0) {
            account.close(Instant.now());
            accountsRepository.store(account);
            return;
        }

        throw new LedgerException(ErrorCode.ACCOUNT_BALANCE_NOT_ZERO, id);
    }

    public BigDecimal getAccountBalance(String accountId) throws LedgerException {
        List<Transaction> transactions = getTransactionHistoryByAccId(accountId);

        return calculateBalance(transactions);
    }

    public List<Transaction> getTransactionHistoryByAccId(String accountId) throws LedgerException {
        accountsRepository.loadById(accountId)
                .orElseThrow(() -> new LedgerException(ErrorCode.ACCOUNT_NOT_FOUND, accountId));

        return transactionRepository.loadTransactionsByAccountId(accountId).orElse(Collections.emptyList());
    }

    public Transaction createTransaction(String accountId, BigDecimal amount) throws LedgerException {
        Account account = accountsRepository.loadById(accountId)
                .orElseThrow(() -> new LedgerException(ErrorCode.ACCOUNT_NOT_FOUND, accountId));

        if (!account.isAllowedForTransaction()) {
            throw new LedgerException(ErrorCode.ACCOUNT_NOT_ACTIVE, accountId);
        }

        BigDecimal accountBalance = calculateBalance(transactionRepository.loadTransactionsByAccountId(accountId).orElse(Collections.emptyList()));
        if (accountBalance.add(amount).compareTo(BigDecimal.ZERO) < 0) {
            throw new LedgerException(ErrorCode.INSUFFICIENT_BALANCE, accountId);
        }

        Transaction transaction = new Transaction(Instant.now(), amount, accountId);
        return transactionRepository.store(transaction);
    }

    private BigDecimal calculateBalance(List<Transaction> transactions) {
        return transactions
                .stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
