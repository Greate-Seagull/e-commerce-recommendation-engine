package com.uit.web_server.checkout.infrastructure.utility;

import com.uit.web_server.checkout.domain.BoughtItem;
import com.uit.web_server.checkout.domain.Checkout;
import com.uit.web_server.checkout.infrastructure.persistence.JpaBoughtItem;
import com.uit.web_server.checkout.infrastructure.persistence.JpaCheckout;
import com.uit.web_server.checkout.presentation.view.CompleteCheckout;
import com.uit.web_server.checkout.presentation.view.SummarizedBoughtItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructCheckoutMapper {
    CompleteCheckout toComplete(Checkout checkout);

    default JpaCheckout toJpa(Checkout checkout) {
        {
            if (checkout == null) {
                return null;
            }

            JpaCheckout jpaCheckout = new JpaCheckout();

            jpaCheckout.setId(checkout.getId());
            jpaCheckout.setAccountId(checkout.getAccountId());
            jpaCheckout.setItems(
                    checkout.getItems().stream()
                            .map(item -> this.toJpaItem(checkout.getId(), item))
                            .toList()
            );
            jpaCheckout.setTotal(checkout.getTotal());

            return jpaCheckout;
        }
    }

    JpaBoughtItem toJpaItem(String checkoutId, BoughtItem item);

    Checkout toDomain(JpaCheckout jpaCheckout);

    SummarizedBoughtItem toSummarized(JpaBoughtItem jpaBoughtItem);
}
