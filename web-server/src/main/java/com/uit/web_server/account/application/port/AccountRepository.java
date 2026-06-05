package com.uit.web_server.account.application.port;

import com.uit.web_server.account.domain.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    boolean exist(String username);

    void save(Account account);

    Optional<Account> getByUsername(String username);

    Optional<Account> getById(String accountId);

    boolean existById(String accountId);

    void saveAll(List<Account> accounts);
}
