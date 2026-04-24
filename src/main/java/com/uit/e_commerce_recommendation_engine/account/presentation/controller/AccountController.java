package com.uit.e_commerce_recommendation_engine.account.presentation.controller;

import com.uit.e_commerce_recommendation_engine.account.application.command.AccountCommandHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
public class AccountController {
    private final AccountCommandHandler commandHandler;

    public AccountController(AccountCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }
}
