package com.uit.e_commerce_recommendation_engine.account.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.*;
import com.uit.e_commerce_recommendation_engine.account.domain.Account;
import com.uit.e_commerce_recommendation_engine.account.domain.Role;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountCreation;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountUpload;
import com.uit.e_commerce_recommendation_engine.optimization.parallel.port.ParallelHandler;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.HashSet;
import java.util.List;

@Component
@Transactional
public class AccountCommandHandler {
    private final AccountRepository repo;
    private final CryptoService crypto;
    private final TokenService token;
    private final CsvService csv;
    private final JpaAccountProjection projection;
    private final ParallelHandler parallelHandler;

    public AccountCommandHandler(AccountRepository repo, CryptoService encrypt, TokenService token, CsvService csv, JpaAccountProjection projection, ParallelHandler parallelHandler) {
        this.repo = repo;
        this.crypto = encrypt;
        this.token = token;
        this.csv = csv;
        this.projection = projection;
        this.parallelHandler = parallelHandler;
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

    public void uploadFromCsv(InputStream inputStream) {
        List<AccountUpload> upload = this.csv.toAccountUpload(inputStream);
        this.upload(upload);
    }

    private void upload(List<AccountUpload> upload) {
        this.requireUnique(upload);
        this.requireNotExisting(upload);
        List<Account> accounts = this.process(upload);
        this.repo.saveAll(accounts);
    }

    private @NonNull List<Account> process(List<AccountUpload> upload) {
        List<Account> accounts = upload.parallelStream()
                .map(this::create)
                .toList();
        return accounts;
    }

    private void requireNotExisting(List<AccountUpload> upload) {
        List<String> usernames = upload.parallelStream()
                .map(AccountUpload::username)
                .toList();
        List<String> existingUsername = this.projection.getExistingUsernames(usernames);
        if (!existingUsername.isEmpty())
            throw new IllegalArgumentException(String.format("Username already exists: %s", String.join(",", existingUsername)));
    }

    private void requireUnique(List<AccountUpload> upload) {
        var unique = new HashSet<String>();
        for (var accountUpload : upload) {
            if (unique.contains(accountUpload.username()))
                throw new IllegalArgumentException(String.format("Duplicate username %s", accountUpload.username()));
            unique.add(accountUpload.username());
        }
    }

    public Account create(AccountUpload upload) {
        String hashed = this.crypto.hash(upload.password());
        return Account.requestFor(upload.username(), hashed, upload.roles());
    }
}