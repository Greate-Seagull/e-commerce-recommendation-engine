package com.uit.web_server.promotion.infrastructure.utility;

import com.uit.web_server.promotion.domain.Promotion;
import com.uit.web_server.promotion.infrastructure.persistence.JpaPromotion;
import com.uit.web_server.promotion.presentation.view.CompletePromotion;
import com.uit.web_server.promotion.presentation.view.PromotionModification;
import com.uit.web_server.promotion.presentation.view.SummarizedPromotion;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapStructPromotionMapper {
    JpaPromotion toJpa(Promotion promotion);

    Promotion toDomain(JpaPromotion jpaPromotion);

    CompletePromotion toComplete(Promotion promotion);

    SummarizedPromotion toSummarized(JpaPromotion jpaPromotion);

    PromotionModification toModification(Promotion promotion);
}
