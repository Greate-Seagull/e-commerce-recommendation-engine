package com.uit.e_commerce_recommendation_engine.account.domain;

import com.uit.e_commerce_recommendation_engine.web.AppException;

public enum Role {
    BUYER,
    SELLER;

    public static Role from(String role) {
        for (Role value : Role.values()) {
            if (value.name().equalsIgnoreCase(role))
                return value;
        }
        throw new AppException(String.format("Requested role is invalid %s", role));
    }
}
