package com.uit.e_commerce_recommendation_engine.presentation.controller.account;

import java.util.Optional;

public interface AccountRepository {
    boolean exist(String username);

    void save(Account account);

    Optional<Account> getByUsername(String username);

    Optional<Account> getById(String accountId);
}
