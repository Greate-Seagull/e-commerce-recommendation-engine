package com.uit.e_commerce_recommendation_engine.account.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.account.application.port.CryptoService;
import com.uit.e_commerce_recommendation_engine.account.application.port.TokenService;
import com.uit.e_commerce_recommendation_engine.account.domain.Account;
import com.uit.e_commerce_recommendation_engine.account.domain.Role;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountCreation;
import org.springframework.stereotype.Component;

@Component
public class AccountCommandHandler {
    private final AccountRepository repo;
    private final CryptoService crypto;
    private final TokenService token;

    public AccountCommandHandler(AccountRepository repo, CryptoService encrypt, TokenService token) {
        this.repo = repo;
        this.crypto = encrypt;
        this.token = token;
    }

    public String signUp(AccountCreation request) {
        boolean isExist = this.repo.exist(request.username());
        if (isExist)
            throw new IllegalArgumentException("Username already exists");

        String hashed = this.crypto.hash(request.password());
        Account account = Account.create(request.username(), hashed);
        this.repo.save(account);
        return this.token.generate(account.getId(), account.getRoles());
    }

    public String signIn(AccountCreation request) {
        Account account = this.repo.getByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!this.crypto.matches(request.password(), account.getPassword()))
            throw new IllegalArgumentException("Invalid username or password");

        return this.token.generate(account.getId(), account.getRoles());
    }

    public String authorizeSeller(String accountId) {
        Account account = this.repo.getById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account does not exist"));
        account.grant(Role.SELLER);
        this.repo.save(account);
        return this.token.generate(account.getId(), account.getRoles());
    }
}
