package com.uit.e_commerce_recommendation_engine.account.domain;

import com.uit.e_commerce_recommendation_engine.web.AppException;

import java.util.*;

public class Account {
    private String id;
    private String username;
    private String password;
    private Set<Role> roles = new HashSet<>();

    private Account() {
    }

    public Account(String id, String password, String username, Set<Role> roles) {
        this.id = id;
        this.password = password;
        this.username = username;
        this.roles = roles;
    }

    public static Account create(String username, String hashed) {
        Account account = new Account();
        account.id = UUID.randomUUID().toString();
        account.grant(Role.BUYER);
        account.setUsername(username);
        account.password = hashed;
        return account;
    }

    public static Account requestFor(String username, String hashed, List<String> roles) {
        Account account = create(username, hashed);
        for (var role : roles)
            account.grant(Role.from(role));
        return account;
    }

    public void grant(Role role) {
        this.roles.add(role);
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    private void setUsername(String username) {
        if (username == null || username.isBlank())
            throw new AppException("Username cannot be null or blank");
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public Set<Role> getRoles() {
        return Collections.unmodifiableSet(roles);
    }
}
