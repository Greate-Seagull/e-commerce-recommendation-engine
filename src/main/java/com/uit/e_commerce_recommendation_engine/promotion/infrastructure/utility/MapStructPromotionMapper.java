package com.uit.e_commerce_recommendation_engine.promotion.infrastructure.utility;

import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence.JpaPromotion;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.CompletePromotion;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapStructPromotionMapper {
    JpaPromotion toJpa(Promotion promotion);

    Promotion toDomain(JpaPromotion jpaPromotion);

    CompletePromotion toComplete(Promotion promotion);

    CompletePromotion toSummarized(JpaPromotion jpaPromotion);
}
