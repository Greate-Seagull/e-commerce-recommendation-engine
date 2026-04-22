package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructCartMapper {
    CartModification toModification(Cart cart);
}
