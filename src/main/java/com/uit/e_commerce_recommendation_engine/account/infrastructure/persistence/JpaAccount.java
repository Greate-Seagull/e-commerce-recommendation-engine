package com.uit.e_commerce_recommendation_engine.account.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

import java.util.Collection;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class JpaAccount implements Persistable<String> {
    @Id
    private String id;
    private String username;
    private String password;
    private Collection<String> roles;

    @Transient
    private boolean isNew = true;

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostPersist
    @PostLoad
    public void markNotNew() {
        isNew = false;
    }
}
