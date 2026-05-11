package com.uit.e_commerce_recommendation_engine.account.application.port;

import com.uit.e_commerce_recommendation_engine.account.domain.Account;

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
