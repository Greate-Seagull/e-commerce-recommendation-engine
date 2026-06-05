package com.uit.web_server.account.infrastructure.projection;

import com.uit.web_server.account.infrastructure.persistence.JpaAccount;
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
