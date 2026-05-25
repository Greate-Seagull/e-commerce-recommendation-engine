package com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class JpaAccount {
    @Id
    private String id;
    private String username;
    private String password;
    private Collection<String> roles;

//    @Transient
//    private boolean isNew = true;
//
//    @Override
//    public boolean isNew() {
//        return isNew;
//    }
//
//    @PostPersist
//    @PostLoad
//    public void markNotNew() {
//        isNew = false;
//    }
}
