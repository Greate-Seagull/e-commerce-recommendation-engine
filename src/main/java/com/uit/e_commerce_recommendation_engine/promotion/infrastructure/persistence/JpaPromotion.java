package com.uit.e_commerce_recommendation_engine.promotion.infrastructure.persistence;

import com.uit.e_commerce_recommendation_engine.promotion.domain.PromotionType;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.page.SortableField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.Set;

@Entity
@Table(name = "promotions")
@Getter
@Setter
public class JpaPromotion {
    @Id
    private String id;
    private String accountId;
    @SortableField(isDefault = true)
    private int value;
    @Enumerated(EnumType.STRING)
    private PromotionType type;
    @SortableField
    private ZonedDateTime validFrom;
    @SortableField
    private ZonedDateTime validTo;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "applies",
            joinColumns = @JoinColumn(name = "promotion_id")
    )
    @Column(name = "product_id")
    private Set<String> products;
}
