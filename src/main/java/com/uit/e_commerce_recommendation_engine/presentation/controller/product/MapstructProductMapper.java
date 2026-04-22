package com.uit.e_commerce_recommendation_engine.presentation.controller.product;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructProductMapper {
    CompleteProduct toComplete(Product product);
    ProductModification toModification(Product product);
    JpaProduct toJpa(Product product);
    Product toDomain(JpaProduct jpaProduct);
}
