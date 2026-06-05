package com.uit.web_server.checkout.infrastructure.persistence;

import com.uit.web_server.checkout.application.port.CheckoutRepository;
import com.uit.web_server.checkout.domain.Checkout;
import com.uit.web_server.checkout.infrastructure.utility.MapstructCheckoutMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpringDataCheckoutRepository implements CheckoutRepository {
    private final JpaCheckoutRepository repo;
    private final MapstructCheckoutMapper mapper;

    public SpringDataCheckoutRepository(JpaCheckoutRepository repo, MapstructCheckoutMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public void save(Checkout checkout) {
        this.repo.save(this.mapper.toJpa(checkout));
    }

    @Override
    public List<Checkout> getAll() {
        return this.repo.findAll().stream()
                .map(this.mapper::toDomain)
                .toList();
    }
}
