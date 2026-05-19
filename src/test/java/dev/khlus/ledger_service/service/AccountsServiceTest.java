package dev.khlus.ledger_service.service;

import dev.khlus.ledger_service.exception.ErrorCode;
import dev.khlus.ledger_service.exception.LedgerException;
import dev.khlus.ledger_service.model.Account;
import dev.khlus.ledger_service.model.Transaction;
import dev.khlus.ledger_service.repository.AccountsRepository;
import dev.khlus.ledger_service.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountsServiceTest {

    private static final String ACCOUNT_ID = "550e8400-e29b-41d4-a716-446655440000";

    @Mock
    private AccountsRepository accountsRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountsService accountsService;

    // ---- createAccount ----

    @Test
    void createAccount_storesAndReturnsAccount() {
        Account stored = activeAccount(ACCOUNT_ID);
        when(accountsRepository.store(any(Account.class))).thenReturn(stored);

        Account result = accountsService.createAccount();

        assertThat(result.getId()).isEqualTo(ACCOUNT_ID);
        verify(accountsRepository).store(any(Account.class));
    }

    // ---- closeAccount ----

    @Test
    void closeAccount_accountNotFound_throwsWithAccountNotFound() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountsService.closeAccount(ACCOUNT_ID))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    @Test
    void closeAccount_alreadyClosed_throwsWithAccountAlreadyClosed() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(closedAccount(ACCOUNT_ID)));

        assertThatThrownBy(() -> accountsService.closeAccount(ACCOUNT_ID))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_ALREADY_CLOSED));
    }

    @Test
    void closeAccount_nonZeroBalance_throwsWithAccountBalanceNotZero() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID))
                .thenReturn(Optional.of(List.of(transaction(ACCOUNT_ID, new BigDecimal("100.00")))));

        assertThatThrownBy(() -> accountsService.closeAccount(ACCOUNT_ID))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_BALANCE_NOT_ZERO));
    }

    @Test
    void closeAccount_zeroBalance_closesAccountSuccessfully() throws LedgerException {
        Account account = activeAccount(ACCOUNT_ID);
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(account));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.empty());
        when(accountsRepository.store(account)).thenReturn(account);

        accountsService.closeAccount(ACCOUNT_ID);

        assertThat(account.isClosed()).isTrue();
        verify(accountsRepository).store(account);
    }

    @Test
    void closeAccount_balanceFromDepositsAndWithdrawalsIsZero_closes() throws LedgerException {
        Account account = activeAccount(ACCOUNT_ID);
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(account));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.of(List.of(
                transaction(ACCOUNT_ID, new BigDecimal("100.00")),
                transaction(ACCOUNT_ID, new BigDecimal("-100.00"))
        )));
        when(accountsRepository.store(account)).thenReturn(account);

        accountsService.closeAccount(ACCOUNT_ID);

        assertThat(account.isClosed()).isTrue();
    }

    // ---- getAccountBalance ----

    @Test
    void getAccountBalance_accountNotFound_throwsWithAccountNotFound() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountsService.getAccountBalance(ACCOUNT_ID))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    @Test
    void getAccountBalance_noTransactions_returnsZero() throws LedgerException {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.empty());

        BigDecimal balance = accountsService.getAccountBalance(ACCOUNT_ID);

        assertThat(balance).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getAccountBalance_withDepositsAndWithdrawals_returnsCorrectSum() throws LedgerException {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.of(List.of(
                transaction(ACCOUNT_ID, new BigDecimal("100.00")),
                transaction(ACCOUNT_ID, new BigDecimal("50.00")),
                transaction(ACCOUNT_ID, new BigDecimal("-30.00"))
        )));

        BigDecimal balance = accountsService.getAccountBalance(ACCOUNT_ID);

        assertThat(balance).isEqualByComparingTo(new BigDecimal("120.00"));
    }

    // ---- getTransactionHistoryByAccId ----

    @Test
    void getTransactionHistory_accountNotFound_throwsWithAccountNotFound() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountsService.getTransactionHistoryByAccId(ACCOUNT_ID))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    @Test
    void getTransactionHistory_noTransactions_returnsEmptyList() throws LedgerException {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.empty());

        List<Transaction> result = accountsService.getTransactionHistoryByAccId(ACCOUNT_ID);

        assertThat(result).isEmpty();
    }

    // ---- createTransaction ----

    @Test
    void createTransaction_accountNotFound_throwsWithAccountNotFound() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("10.00")))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    @Test
    void createTransaction_accountClosed_throwsWithAccountNotActive() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(closedAccount(ACCOUNT_ID)));

        assertThatThrownBy(() -> accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("10.00")))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.ACCOUNT_NOT_ACTIVE));
    }

    @Test
    void createTransaction_withdrawalExceedsBalance_throwsWithInsufficientBalance() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID))
                .thenReturn(Optional.of(List.of(transaction(ACCOUNT_ID, new BigDecimal("50.00")))));

        assertThatThrownBy(() -> accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("-50.01")))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.INSUFFICIENT_BALANCE));
    }

    @Test
    void createTransaction_withdrawalFromEmptyAccount_throwsWithInsufficientBalance() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("-0.01")))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.INSUFFICIENT_BALANCE));
    }

    @Test
    void createTransaction_deposit_storesAndReturnsTransaction() throws LedgerException {
        Transaction stored = transaction(ACCOUNT_ID, new BigDecimal("100.00"));
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID)).thenReturn(Optional.empty());
        when(transactionRepository.store(any(Transaction.class))).thenReturn(stored);

        Transaction result = accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("100.00"));

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(result.getAccountId()).isEqualTo(ACCOUNT_ID);
        verify(transactionRepository).store(any(Transaction.class));
    }

    @Test
    void createTransaction_withdrawalExactlyDepletingBalance_succeeds() throws LedgerException {
        Transaction stored = transaction(ACCOUNT_ID, new BigDecimal("-50.00"));
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.of(activeAccount(ACCOUNT_ID)));
        when(transactionRepository.loadTransactionsByAccountId(ACCOUNT_ID))
                .thenReturn(Optional.of(List.of(transaction(ACCOUNT_ID, new BigDecimal("50.00")))));
        when(transactionRepository.store(any(Transaction.class))).thenReturn(stored);

        Transaction result = accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("-50.00"));

        assertThat(result.getAmount()).isEqualByComparingTo(new BigDecimal("-50.00"));
    }

    @Test
    void createTransaction_exceptionCarriesAccountId() {
        when(accountsRepository.loadById(ACCOUNT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountsService.createTransaction(ACCOUNT_ID, new BigDecimal("10.00")))
                .isInstanceOf(LedgerException.class)
                .satisfies(ex -> assertThat(((LedgerException) ex).getAccountId())
                        .isEqualTo(ACCOUNT_ID));
    }

    // ---- helpers ----

    private static Account activeAccount(String id) {
        Account account = new Account(Instant.now());
        account.setId(id);
        return account;
    }

    private static Account closedAccount(String id) {
        Account account = new Account(Instant.now());
        account.setId(id);
        account.close(Instant.now());
        return account;
    }

    private static Transaction transaction(String accountId, BigDecimal amount) {
        Transaction tx = new Transaction(Instant.now(), amount, accountId);
        tx.setId(UUID.randomUUID().toString());
        return tx;
    }
}