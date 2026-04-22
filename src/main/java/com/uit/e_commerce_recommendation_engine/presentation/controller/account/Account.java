package com.uit.e_commerce_recommendation_engine.presentation.controller.account;

import java.util.List;
import java.util.UUID;

public class Account {
    private final String id;
    private String username;
    private final String password;
    private List<Role> roles;

    public Account(String username, String hashed) {
        this.id = UUID.randomUUID().toString();
        this.grant(Role.BUYER);
        this.setUsername(username);
        this.password = hashed;
    }

    public void grant(Role role) {
        this.roles.add(role);
    }

    private void setUsername(String username) {
        if(username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be null or blank");
        this.username = username;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public boolean authenticate(String hashed) {
        return this.password.equals(hashed);
    }
}
