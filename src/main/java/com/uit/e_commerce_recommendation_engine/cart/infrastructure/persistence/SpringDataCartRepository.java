package com.uit.e_commerce_recommendation_engine.cart.infrastructure.persistence;

import com.uit.e_commerce_recommendation_engine.cart.application.port.CartRepository;
import com.uit.e_commerce_recommendation_engine.cart.domain.Cart;
import com.uit.e_commerce_recommendation_engine.cart.infrastructure.utility.MapstructCartMapper;
import org.springframework.stereotype.Component;

@Component
public class SpringDataCartRepository implements CartRepository {
    private final JpaCartRepository repo;
    private final MapstructCartMapper mapper;

    public SpringDataCartRepository(JpaCartRepository repo, MapstructCartMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Cart getByAccount(String accountId) {
        return this.mapper.toDomain(accountId, this.repo.findAllById_AccountId(accountId));
    }

    @Override
    public void save(Cart cart) {
        this.repo.saveAll(this.mapper.toJpa(cart));
    }

    @Override
    public void remove(String accountId, String productId) {
        this.repo.deleteById(new JpaCartItemId(accountId, productId));
    }

    @Override
    public void clear(String accountId) {
        this.repo.deleteAllById_AccountId(accountId);
    }
}
