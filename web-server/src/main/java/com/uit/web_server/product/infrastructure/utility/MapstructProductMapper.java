package com.uit.web_server.product.infrastructure.utility;

import com.uit.web_server.product.domain.Product;
import com.uit.web_server.product.infrastructure.persistence.repository.JpaProduct;
import com.uit.web_server.product.presentation.view.CompleteProduct;
import com.uit.web_server.product.presentation.view.MinimalProduct;
import com.uit.web_server.product.presentation.view.ProductModification;
import com.uit.web_server.product.presentation.view.SummarizedProduct;
import com.uit.web_server.utils.fetching_strategy.cursor.type.IdCursor;
import com.uit.web_server.utils.fetching_strategy.cursor.type.KeysetCursor;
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
