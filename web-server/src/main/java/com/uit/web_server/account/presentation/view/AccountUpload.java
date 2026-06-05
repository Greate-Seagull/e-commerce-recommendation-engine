package com.uit.web_server.account.presentation.view;

import java.util.List;

public record AccountUpload(
        String username,
        String password,
        List<String> roles
) {
}
