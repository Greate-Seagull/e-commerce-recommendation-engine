package com.uit.e_commerce_recommendation_engine.presentation.controller.account;

import com.uit.e_commerce_recommendation_engine.presentation.controller.product.CurrentAccount;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthorizationController {
    private final AccountCommandHandler commandHandler;

    public AuthorizationController(AccountCommandHandler commandHandler) {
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
    public ResponseEntity authorizeSeller(@CurrentAccount String accountId) {
        this.commandHandler.authorizeSeller(accountId);
        return ResponseEntity.noContent().build();
    }
}
