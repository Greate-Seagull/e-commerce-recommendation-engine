package com.uit.e_commerce_recommendation_engine.account.application.port;

import com.uit.e_commerce_recommendation_engine.account.domain.Role;

import java.util.Set;

public interface TokenService {
    String generate(String id, Set<Role> roles);
}
