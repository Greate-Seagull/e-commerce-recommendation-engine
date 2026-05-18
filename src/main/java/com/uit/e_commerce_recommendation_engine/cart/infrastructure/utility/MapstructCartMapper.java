package com.uit.e_commerce_recommendation_engine.cart.infrastructure.utility;

import com.uit.e_commerce_recommendation_engine.cart.domain.Cart;
import com.uit.e_commerce_recommendation_engine.cart.domain.LineItem;
import com.uit.e_commerce_recommendation_engine.cart.infrastructure.persistence.JpaCartItem;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CartModification;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CompleteCart;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.CompleteLineItem;
import com.uit.e_commerce_recommendation_engine.cart.presentation.view.LineItemModification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Collection;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface MapstructCartMapper {
    default CartModification toModification(Cart cart) {
        return new CartModification(
                cart.getItems().values()
                        .stream().map(this::toItemModification)
                        .toList()
        );
    }

    LineItemModification toItemModification(LineItem lineItem);

    default CompleteCart toComplete(Cart cart) {
        return new CompleteCart(
                cart.getItems().values()
                        .stream().map(this::toCompleteItem)
                        .toList()
        );
    }

    CompleteLineItem toCompleteItem(LineItem lineItem);

    default Cart toDomain(String accountId, Collection<JpaCartItem> jpaItems) {
        return new Cart(accountId, jpaItems.stream().map(this::toDomainItem)
                .collect(Collectors.toList())
        );
    }

    default Collection<JpaCartItem> toJpa(Cart cart) {
        return cart.getItems().values()
                .stream()
                .map(item -> this.toJpaItem(cart.getAccountId(), item))
                .collect(Collectors.toList());
    }

    @Mapping(target = "productId", source = "id.productId")
    LineItem toDomainItem(JpaCartItem jpaCartItem);

    @Mapping(target = "id.accountId", source = "accountId")
    @Mapping(target = "id.productId", source = "lineItem.productId")
    JpaCartItem toJpaItem(String accountId, LineItem lineItem);
}
