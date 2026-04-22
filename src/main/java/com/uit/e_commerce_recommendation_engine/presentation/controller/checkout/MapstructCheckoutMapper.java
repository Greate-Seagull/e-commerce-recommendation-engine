package com.uit.e_commerce_recommendation_engine.presentation.controller.checkout;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructCheckoutMapper {
    CompleteCheckout toComplete(Checkout checkout);
}
