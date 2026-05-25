package com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence;

import com.uit.e_commerce_recommendation_engine.promotion.application.port.PromotionRepository;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.utility.MapStructPromotionMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SpringDataPromotionRepository implements PromotionRepository {
    private final JpaPromotionRepository promotionRepo;
    private final MapStructPromotionMapper mapper;

    public SpringDataPromotionRepository(
            JpaPromotionRepository promotionRepo,
            MapStructPromotionMapper mapper
    ) {
        this.promotionRepo = promotionRepo;
        this.mapper = mapper;
    }

    @Override
    public void save(Promotion promotion) {
        this.promotionRepo.save(this.mapper.toJpa(promotion));
    }

    @Override
    public Optional<Promotion> getById(String promotionId) {
        return this.promotionRepo.findById(promotionId).map(this.mapper::toDomain);
    }

    @Override
    public Optional<Promotion> getById(String promotionId, String accountId) {
        return this.promotionRepo.findByIdAndAccountId(promotionId, accountId).map(this.mapper::toDomain);
    }

    @Override
    public void deleteById(String promotionId, String accountId) {
        this.promotionRepo.deleteByIdAndAccountId(promotionId, accountId);
    }

    @Override
    public boolean existsByAccountId(String accountId, String promotionId) {
        return this.promotionRepo.existsByIdAndAccountId(promotionId, accountId);
    }
}
