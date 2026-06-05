package com.uit.web_server.account.presentation.controller;

import com.uit.web_server.account.application.command.AccountCommandHandler;
import com.uit.web_server.security.authentication.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me/auth")
public class MyAuthenticationController {
    private final AccountCommandHandler commandHandler;

    public MyAuthenticationController(AccountCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping("/authorize-seller")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity authorizeSeller() {
        String token = this.commandHandler.authorizeSeller(SecurityUtils.getRequiredAccountId());
        return ResponseEntity.ok(token);
    }
}
