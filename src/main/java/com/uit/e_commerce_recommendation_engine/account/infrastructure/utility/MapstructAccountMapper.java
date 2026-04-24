package com.uit.e_commerce_recommendation_engine.account.infrastructure.utility;

import com.uit.e_commerce_recommendation_engine.account.domain.Account;
import com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence.JpaAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructAccountMapper {
    JpaAccount toJpa(Account account);

    Account toDomain(JpaAccount jpaAccount);
}
