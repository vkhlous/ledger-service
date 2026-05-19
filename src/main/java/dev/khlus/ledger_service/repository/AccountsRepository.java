package dev.khlus.ledger_service.repository;

import dev.khlus.ledger_service.model.Account;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AccountsRepository {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public Account store(Account account) {

        if (account.getId() == null) {
            String id = UUID.randomUUID().toString();
            account.setId(id);
        }
        accounts.put(account.getId(), account);
        return account;
    }

    public Optional<Account> loadById(String id) {
        return Optional.ofNullable(accounts.get(id));
    }


}
