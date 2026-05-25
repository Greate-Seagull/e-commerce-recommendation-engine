package com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.predicate;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.ComparableExpression;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.core.types.dsl.SimpleExpression;
import com.querydsl.core.types.dsl.StringPath;
import com.uit.e_commerce_recommendation_engine.checkout.infrastructure.persistence.QJpaBoughtItem;
import com.uit.e_commerce_recommendation_engine.checkout.presentation.view.BoughtItemQuery;
import com.uit.e_commerce_recommendation_engine.product.infrastructure.persistence.QJpaProduct;
import com.uit.e_commerce_recommendation_engine.product.presentation.view.ProductQuery;
import com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence.QJpaPromotion;
import com.uit.e_commerce_recommendation_engine.promotion.presentation.view.PromotionQuery;

public class QueryDslPredicateBuilder {
    private QueryDslPredicateBuilder() {
    }

    private static Predicate like(StringPath queriedField, String queriedValue) {
        if (queriedValue == null || queriedValue.isBlank())
            return null;
        return queriedField.likeIgnoreCase("%" + queriedValue + "%");
    }

    private static <T extends Number & Comparable<?>> Predicate min(NumberExpression<T> queriedField, T queriedValue) {
        if (queriedValue == null)
            return null;
        return queriedField.goe(queriedValue);
    }

    private static <T extends Number & Comparable<?>> Predicate max(NumberExpression<T> queriedField, T queriedValue) {
        if (queriedValue == null)
            return null;
        return queriedField.loe(queriedValue);
    }

    private static <T extends Comparable<?>> Predicate min(ComparableExpression<T> queriedField, T queriedValue) {
        if (queriedValue == null)
            return null;
        return queriedField.goe(queriedValue);
    }

    private static <T extends Comparable<?>> Predicate max(ComparableExpression<T> queriedField, T queriedValue) {
        if (queriedValue == null)
            return null;
        return queriedField.loe(queriedValue);
    }

    private static <T> Predicate exact(SimpleExpression<T> queriedField, T queriedValue) {
        if (queriedValue == null)
            return null;
        return queriedField.eq(queriedValue);
    }

    public static BooleanBuilder from(BoughtItemQuery query, String accountId) {
        QJpaBoughtItem boughtItem = QJpaBoughtItem.jpaBoughtItem;
        return new BooleanBuilder()
                .and(boughtItem.checkout.accountId.eq(accountId))
                .and(exact(boughtItem.checkoutId, query.checkoutId()))
                .and(min(boughtItem.quantity, query.fromQuantity()))
                .and(max(boughtItem.quantity, query.toQuantity()))
                .and(min(boughtItem.barePrice, query.fromBarePrice()))
                .and(max(boughtItem.barePrice, query.toBarePrice()))
                .and(min(boughtItem.discountValue, query.fromDiscountValue()))
                .and(max(boughtItem.discountValue, query.toDiscountValue()))
                .and(like(boughtItem.productName, query.productName()))
                ;
    }

    public static BooleanBuilder from(ProductQuery query, String accountId) {
        QJpaProduct product = QJpaProduct.jpaProduct;
        return from(query)
                .and(exact(product.accountId, accountId));
    }

    public static BooleanBuilder from(ProductQuery query) {
        QJpaProduct product = QJpaProduct.jpaProduct;
        return new BooleanBuilder()
                .and(exact(product.id, query.id()))
                .and(like(product.name, query.name()))
                .and(min(product.quantity, query.minQuantity()))
                .and(max(product.quantity, query.maxQuantity()))
                .and(min(product.price, query.minPrice()))
                .and(max(product.price, query.maxPrice()))
                .and(min(product.ratingScore, query.minRatingScore()))
                .and(max(product.ratingScore, query.maxRatingScore()))
                .and(min(product.ratingCount, query.minRatingCount()))
                .and(max(product.ratingCount, query.maxRatingCount()))
                .and(min(product.sellingCount, query.minSellingCount()))
                .and(max(product.sellingCount, query.maxSellingCount()))
                ;
    }

    public static Predicate from(PromotionQuery query, String accountId) {
        QJpaPromotion promotion = QJpaPromotion.jpaPromotion;
        return new BooleanBuilder()
                .and(exact(promotion.accountId, accountId))
                .and(min(promotion.value, query.fromValue()))
                .and(max(promotion.value, query.toValue()))
                .and(min(promotion.validFrom, query.minValidFrom()))
                .and(max(promotion.validFrom, query.maxValidFrom()))
                .and(min(promotion.validTo, query.minValidTo()))
                .and(max(promotion.validTo, query.maxValidTo()))
                .and(exact(promotion.type, query.type()))
                ;
    }
}
