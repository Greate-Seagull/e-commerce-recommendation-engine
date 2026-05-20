package com.uit.e_commerce_recommendation_engine.product.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.JpaProduct;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.Repository;

public interface JpaProductProjection extends Repository<JpaProduct, String>, JpaSpecificationExecutor<JpaProduct>, QuerydslPredicateExecutor<JpaProduct> {
}
