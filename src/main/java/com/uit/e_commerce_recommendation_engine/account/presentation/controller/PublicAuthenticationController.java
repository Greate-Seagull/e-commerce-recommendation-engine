package com.uit.e_commerce_recommendation_engine.account.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.application.command.AccountCommandHandler;
import com.uit.e_commerce_recommendation_engine.account.presentation.view.AccountCreation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/auth")
public class PublicAuthenticationController {
    private final AccountCommandHandler commandHandler;

    public PublicAuthenticationController(AccountCommandHandler commandHandler) {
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
}
