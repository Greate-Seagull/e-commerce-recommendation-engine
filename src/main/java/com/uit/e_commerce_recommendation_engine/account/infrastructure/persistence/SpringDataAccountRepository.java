package com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence;

import com.uit.e_commerce_recommendation_engine.account.application.port.AccountRepository;
import com.uit.e_commerce_recommendation_engine.account.domain.Account;
import com.uit.e_commerce_recommendation_engine.account.infrastructure.utility.MapstructAccountMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class SpringDataAccountRepository implements AccountRepository {
    private final JpaAccountRepository repo;
    private final MapstructAccountMapper mapper;

    public SpringDataAccountRepository(JpaAccountRepository repo, MapstructAccountMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public boolean exist(String username) {
        return this.repo.existsByUsername(username);
    }

    @Override
    public void save(Account account) {
        this.repo.save(this.mapper.toJpa(account));
    }

    @Override
    public Optional<Account> getByUsername(String username) {
        return this.repo.findByUsername(username).map(this.mapper::toDomain);
    }

    @Override
    public Optional<Account> getById(String accountId) {
        return this.repo.findById(accountId).map(this.mapper::toDomain);
    }

    @Override
    public boolean existById(String accountId) {
        return this.repo.existsById(accountId);
    }

    @Override
    public void saveAll(List<Account> accounts) {
        List<JpaAccount> rows = accounts.parallelStream()
                .map(this.mapper::toJpa)
                .toList();
        this.repo.saveAll(rows);
    }
}
