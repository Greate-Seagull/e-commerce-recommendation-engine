package com.uit.web_server.account.infrastructure.utility;

import com.uit.web_server.account.domain.Account;
import com.uit.web_server.account.infrastructure.persistence.JpaAccount;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructAccountMapper {
    JpaAccount toJpa(Account account);

    Account toDomain(JpaAccount jpaAccount);
}
