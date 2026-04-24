package com.uit.e_commerce_recommendation_engine.account.domain;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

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
            throw new IllegalArgumentException("Username cannot be null or blank");
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public Set<Role> getRoles() {
        return Collections.unmodifiableSet(roles);
    }
}
