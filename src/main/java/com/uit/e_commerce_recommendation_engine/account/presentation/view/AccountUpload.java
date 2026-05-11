package com.uit.e_commerce_recommendation_engine.account.presentation.view;

import java.util.List;

public record AccountUpload(
        String username,
        String password,
        List<String> roles
) {
}
