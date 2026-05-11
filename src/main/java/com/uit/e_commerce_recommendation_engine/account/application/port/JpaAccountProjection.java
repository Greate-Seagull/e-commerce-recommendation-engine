package com.uit.e_commerce_recommendation_engine.account.application.port;

import com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence.JpaAccount;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaAccountProjection extends Repository<JpaAccount, String> {

    @Query("SELECT a.username " +
            "FROM JpaAccount a " +
            "WHERE a.username IN :usernames")
    List<String> getExistingUsernames(@Param("usernames") List<String> usernames);
}
