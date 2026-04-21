package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class SpringDataPromotionRepository implements PromotionRepository {
    private final JpaPromotionRepository promotionRepo;
    private final JpaApplyRepository applyRepo;
    private final MapStructPromotionMapper mapper;

    public SpringDataPromotionRepository(
            JpaPromotionRepository promotionRepo,
            JpaApplyRepository applyRepo,
            MapStructPromotionMapper mapper
    ) {
        this.promotionRepo = promotionRepo;
        this.applyRepo = applyRepo;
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
    public void apply(String promotion, List<String> products) {
        List<JpaApply> applies = products.stream()
                .map(productId -> {
                    JpaApply apply = new JpaApply();
                    apply.setPromotionId(promotion);
                    apply.setProductId(productId);
                    return apply;
                })
                .toList();

        this.applyRepo.saveAll(applies);
    }
}
