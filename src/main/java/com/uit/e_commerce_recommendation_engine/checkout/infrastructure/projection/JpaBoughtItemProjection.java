package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaBoughtItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

public interface JpaBoughtItemProjection extends JpaRepository<JpaBoughtItem, String>, JpaSpecificationExecutor<JpaBoughtItem>, QuerydslPredicateExecutor<JpaBoughtItem> {
    @Query("SELECT MIN(b.id) " +
            "FROM JpaBoughtItem b")
    Long findMinId();

    @Query("SELECT MAX(b.id) " +
            "FROM JpaBoughtItem b")
    Long findMaxId();
}
