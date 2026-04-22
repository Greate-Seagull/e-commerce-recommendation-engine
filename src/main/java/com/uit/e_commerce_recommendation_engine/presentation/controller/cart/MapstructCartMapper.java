package com.uit.e_commerce_recommendation_engine.presentation.controller.cart;

import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MapstructCartMapper {
    List<LineItemModificationResponse> toModification(Cart cart);
    CompleteCart toComplete(Cart cart);
}
