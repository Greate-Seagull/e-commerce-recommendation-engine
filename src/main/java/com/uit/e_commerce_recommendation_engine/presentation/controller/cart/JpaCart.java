package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
@Setter
@Getter
public class JpaCart {
    @Id
    private String id;
    private String accountId;
    private int total;
    @OneToMany(
        mappedBy = "cart"
    )
    private List<Lineitem> lineitems = new ArrayList<>();
}
