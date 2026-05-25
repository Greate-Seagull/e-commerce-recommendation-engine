package com.uit.e_commerce_recommendation_engine.product.infrastructure.utility;

import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.repository.JpaProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.CompleteProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.MinimalProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductModification;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.SummarizedProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.IdCursor;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.type.KeysetCursor;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MapstructProductMapper {
    CompleteProduct toComplete(Product product);

    ProductModification toModification(Product product);

    JpaProduct toJpa(Product product);

    Product toDomain(JpaProduct jpaProduct);

    SummarizedProduct toSummarized(JpaProduct jpaProduct);

    MinimalProduct toMinimal(KeysetCursor item);

    MinimalProduct toMinimal(IdCursor item);
}
