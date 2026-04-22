package com.uit.e_commerce_recommendation_engine.presentation.controller.account;

import java.util.List;

public interface TokenService {
    String generate(String id, List<Role> roles);
}
