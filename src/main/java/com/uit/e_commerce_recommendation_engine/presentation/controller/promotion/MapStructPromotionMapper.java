package com.uit.e_commerce_recommendation_engine.presentation.controller.promotion;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapStructPromotionMapper {
    JpaPromotion toJpa(Promotion promotion);
    Promotion toDomain(JpaPromotion jpaPromotion);
}
