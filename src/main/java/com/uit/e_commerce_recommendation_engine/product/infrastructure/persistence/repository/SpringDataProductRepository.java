package com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository;

import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.utility.MapstructProductMapper;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
public class SpringDataProductRepository implements ProductRepository {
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

    @Override
    public List<Product> getManyById(List<String> productIds) {
        return this.repo.findAllById(productIds).stream().map(this.mapper::toDomain).toList();
    }

    @Override
    public void saveMany(Collection<Product> products) {
        this.repo.saveAll(products.stream().map(this.mapper::toJpa).toList());
    }

    @Override
    public void deleteById(String id) {
        this.repo.deleteById(id);
    }

    @Override
    public boolean existsByIdInAndAccountIdNot(List<String> productIds, String accountId) {
        return this.repo.existsByIdInAndAccountIdNot(productIds, accountId);
    }
}
