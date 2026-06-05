package com.uit.web_server.promotion.infrastructure.projection;

import com.uit.web_server.promotion.infrastructure.persistence.JpaPromotion;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.Repository;

public interface JpaPromotionProjection extends Repository<JpaPromotion, String>, JpaSpecificationExecutor<JpaPromotion>, QuerydslPredicateExecutor<JpaPromotion> {
}
