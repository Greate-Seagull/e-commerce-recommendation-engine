package com.uit.e_commerce_recommendation_engine.checkout.infrastructure.utility;

import com.uit.e_commerce_recommendation_engine.checkout.domain.BoughtItem;
import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaBoughtItem;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.JpaCheckout;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.CompleteCheckout;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.SummarizedBoughtItem;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructCheckoutMapper {
    CompleteCheckout toComplete(Checkout checkout);

    default JpaCheckout toJpa(Checkout checkout) {
        {
            if ( checkout == null ) {
                return null;
            }

            JpaCheckout jpaCheckout = new JpaCheckout();

            jpaCheckout.setId( checkout.getId() );
            jpaCheckout.setAccountId( checkout.getAccountId() );
            jpaCheckout.setItems(
                    checkout.getItems().stream()
                            .map(item -> this.toJpaItem(checkout.getId(), item))
                            .toList()
            );
            jpaCheckout.setTotal( checkout.getTotal() );

            return jpaCheckout;
        }
    }
    JpaBoughtItem toJpaItem(String checkoutId, BoughtItem item);

    Checkout toDomain(JpaCheckout jpaCheckout);

    SummarizedBoughtItem toSummarized(JpaBoughtItem jpaBoughtItem);
}
