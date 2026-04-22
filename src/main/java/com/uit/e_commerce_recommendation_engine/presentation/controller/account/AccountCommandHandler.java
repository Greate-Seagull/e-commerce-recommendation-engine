package com.uit.e_commerce_recommendation_engine.presentation.controller.account;

public class AccountCommandHandler {
    private final AccountRepository repo;
    private final EncryptionService encrypt;
    private final TokenService token;

    public AccountCommandHandler(AccountRepository repo, EncryptionService encrypt, TokenService token) {
        this.repo = repo;
        this.encrypt = encrypt;
        this.token = token;
    }

    public String signUp(AccountCreation request) {
        boolean isExist = this.repo.exist(request.username());
        if(isExist)
            throw new IllegalArgumentException("Username already exists");

        String hashed = this.encrypt.hash(request.password());
        Account account = new Account(request.username(), hashed);
        this.repo.save(account);
        return this.token.generate(account.getId(), account.getRoles());
    }

    public String signIn(AccountCreation request) {
        Account account = this.repo.getByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        String hashed = this.encrypt.hash(request.password());
        if (!account.authenticate(hashed))
            throw new IllegalArgumentException("Invalid username or password");

        return this.token.generate(account.getId(), account.getRoles());
    }

    public void authorizeSeller(String accountId) {
        Account account = this.repo.getById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account does not exist"));
        account.grant(Role.SELLER);
        this.repo.save(account);
    }
}
