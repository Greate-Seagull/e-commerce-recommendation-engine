package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SpringDataProductRepository implements ProductRepository{
    private final JpaProductRepository repo;
    private final MapstructProductMapper mapper;

    public SpringDataProductRepository(JpaProductRepository repo, MapstructProductMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public void save(Product product) {
        this.repo.save(this.mapper.toJpa(product));
    }

    @Override
    public Optional<Product> getById(String productId) {
        return this.repo.findById(productId).map(this.mapper::toDomain);
    }
}
