package dev.khlus.ledger_service.web.controller;

import dev.khlus.ledger_service.exception.LedgerException;
import dev.khlus.ledger_service.model.Account;
import dev.khlus.ledger_service.model.Transaction;
import dev.khlus.ledger_service.service.AccountsService;
import dev.khlus.ledger_service.web.dto.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/accounts")
@Validated
public class AccountsController {

    private static final String ACCOUNT_ID_PATTERN = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$";

    private final AccountsService accountsService;

    public AccountsController(AccountsService accountsService) {
        this.accountsService = accountsService;
    }

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created successfully")
    })
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AccountResponse> createAccount() {
        Account account = accountsService.createAccount();
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{accountId}")
                .buildAndExpand(account.getId())
                .toUri();
        return ResponseEntity.created(location)
                .body(new AccountResponse(account.getId(), account.getCreatedAt(), account.getStatus()));

    }

    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Account closed successfully"),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account already closed or balance not zero",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account ID format",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/close")
    public ResponseEntity<Void> closeAccount(@PathVariable @Pattern(regexp = ACCOUNT_ID_PATTERN, message = "Invalid account id format")
                                             String id) throws LedgerException {
        accountsService.closeAccount(id);
        return ResponseEntity.noContent().build();
    }

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transaction created"),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Account not active or insufficient balance",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class)))
    })
    @PostMapping(value = "/{id}/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> createTransaction(@PathVariable @Pattern(regexp = ACCOUNT_ID_PATTERN, message = "Invalid account id format") String id,
                                                                 @RequestBody @Valid CreateTransactionRequest request) throws LedgerException {
        Transaction transaction = accountsService.createTransaction(id, request.amount());
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{transactionId}")
                .buildAndExpand(transaction.getId())
                .toUri();
        return ResponseEntity.created(location)
                .body(TransactionResponseMapper.map(transaction));

    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Balance retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account ID format",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class)))
    })
    @GetMapping(value = "/{id}/balance", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable @Pattern(regexp = ACCOUNT_ID_PATTERN, message = "Invalid account id format") String id) throws LedgerException {
        BigDecimal balance = accountsService.getAccountBalance(id);
        return ResponseEntity.ok(new BalanceResponse(id, balance));
    }

    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaction history retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Account not found",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid account ID format",
                    content = @Content(schema = @Schema(implementation = LSErrorResponse.class)))
    })
    @GetMapping(value = "/{id}/transactions", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionsResponse> getTransactions(@PathVariable @Pattern(regexp = ACCOUNT_ID_PATTERN, message = "Invalid account id format") String id) throws LedgerException {
        List<Transaction> transactions = accountsService.getTransactionHistoryByAccId(id);
        return ResponseEntity.ok(TransactionResponseMapper.map(transactions));
    }

}
