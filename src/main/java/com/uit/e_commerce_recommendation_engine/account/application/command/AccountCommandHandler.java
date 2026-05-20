package com.uit.e_commerce_recommendation_engine.account.application.command;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.account.application.port.CryptoService;
import com.uit.e_commerce_recommendation_engine.account.application.port.TokenService;
import com.uit.e_commerce_recommendation_engine.account.domain.Account;
import com.uit.e_commerce_recommendation_engine.account.domain.Role;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountCreation;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountUpload;
import com.uit.e_commerce_recommendation_engine.web.AppException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

@Component
@Transactional
public class AccountCommandHandler {
    private final AccountRepository repo;
    private final CryptoService crypto;
    private final TokenService token;

    public AccountCommandHandler(
            AccountRepository repo,
            CryptoService encrypt,
            TokenService token
    ) {
        this.repo = repo;
        this.crypto = encrypt;
        this.token = token;
    }

    public String signUp(AccountCreation request) {
        boolean isExist = this.repo.exist(request.username());
        if (isExist)
            throw new AppException("Username already exists");

        String hashed = this.crypto.hash(request.password());
        Account account = Account.create(request.username(), hashed);
        this.repo.save(account);
        return this.token.generate(account.getId(), account.getRoles());
    }

    public String signIn(AccountCreation request) {
        Account account = this.repo.getByUsername(request.username())
                .orElseThrow(() -> new AppException("Invalid username or password"));

        if (!this.crypto.matches(request.password(), account.getPassword()))
            throw new AppException("Invalid username or password");

        return this.token.generate(account.getId(), account.getRoles());
    }

    public String authorizeSeller(String accountId) {
        Account account = this.repo.getById(accountId)
                .orElseThrow(() -> new AppException("Account does not exist"));
        account.grant(Role.SELLER);
        this.repo.save(account);
        return this.token.generate(account.getId(), account.getRoles());
    }

    public Account create(AccountUpload upload) {
        String hashed = this.crypto.hash(upload.password());
        return Account.requestFor(upload.username(), hashed, upload.roles());
    }

//    public void uploadFromCsv(InputStream inputStream) {
//        List<AccountUpload> upload = this.csv.toAccountUpload(inputStream);
//        this.upload(upload);
//    }

//    private void upload(List<AccountUpload> upload) {
//        this.requireUnique(upload);
//        this.requireNotExisting(upload);
//        List<Account> accounts = this.process(upload);
//        this.repo.saveAll(accounts);
//    }

//    private @NonNull List<Account> process(List<AccountUpload> upload) {
//        List<Account> accounts = upload.parallelStream()
//                .map(this::create)
//                .toList();
//        return accounts;
//    }
//
//    private void requireNotExisting(List<AccountUpload> upload) {
//        List<String> usernames = upload.parallelStream()
//                .map(AccountUpload::username)
//                .toList();
//        List<String> existingUsername = this.projection.getExistingUsernames(usernames);
//        if (!existingUsername.isEmpty())
//            throw new IllegalArgumentException(String.format("Username already exists: %s", String.join(",", existingUsername)));
//    }

//    private void requireUnique(List<AccountUpload> upload) {
//        var unique = new HashSet<String>();
//        for (var accountUpload : upload) {
//            if (unique.contains(accountUpload.username()))
//                throw new IllegalArgumentException(String.format("Duplicate username %s", accountUpload.username()));
//            unique.add(accountUpload.username());
//        }
//    }
}