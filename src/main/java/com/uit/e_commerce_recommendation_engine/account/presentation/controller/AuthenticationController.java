package com.uit.e_commerce_recommendation_engine.account.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.application.command.AccountCommandHandler;
import com.uit.e_commerce_recommendation_engine.account.presentation.utility.SecurityUtils;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountCreation;
import com.uit.e_commerce_recommendation_engine.account.presentation.utility.CurrentAccount;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AccountCommandHandler commandHandler;

    public AuthenticationController(AccountCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @PostMapping("/sign-up")
    public ResponseEntity signUp(@RequestBody AccountCreation request) {
        String token = this.commandHandler.signUp(request);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/sign-in")
    public ResponseEntity signIn(@RequestBody AccountCreation request) {
        String token = this.commandHandler.signIn(request);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/authorize-seller")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity authorizeSeller() {
        String token = this.commandHandler.authorizeSeller(SecurityUtils.currentAccountId());
        return ResponseEntity.ok(token);
    }
}
