package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.projection;

import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaCheckout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaCheckoutProjection extends Repository<JpaCheckout, String> {
    @Query("SELECT DISTINCT items.productId " +
            "FROM JpaCheckout c " +
            "JOIN c.items items " +
            "WHERE c.accountId=:accountId ")
    List<String> getManyBoughtByAccountId(@Param("accountId") String accountId);
}
