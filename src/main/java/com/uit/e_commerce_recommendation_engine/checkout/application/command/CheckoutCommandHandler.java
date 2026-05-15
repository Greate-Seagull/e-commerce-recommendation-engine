package com.uit.e_commerce_recommendation_engine.checkout.application.command;

import com.uit.e_commerce_recommendation_engine.cart.application.port.CartRepository;
import com.uit.e_commerce_recommendation_engine.cart.domain.Cart;
import com.uit.e_commerce_recommendation_engine.cart.domain.LineItem;
import com.uit.e_commerce_recommendation_engine.checkout.application.port.CheckoutRepository;
import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
import com.uit.e_commerce_recommendation_engine.checkout.domain.CheckoutCart;
import com.uit.e_commerce_recommendation_engine.checkout.domain.RequestedItem;
import com.uit.e_commerce_recommendation_engine.product.application.port.ProductRepository;
import com.uit.e_commerce_recommendation_engine.product.domain.Product;
import com.uit.e_commerce_recommendation_engine.promotion.application.port.PromotionRepository;
import com.uit.e_commerce_recommendation_engine.promotion.domain.Promotion;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Transactional
public class CheckoutCommandHandler {
    private final CartRepository cartRepo;
    private final ProductRepository productRepo;
    private final PromotionRepository promotionRepo;
    private final CheckoutRepository checkoutRepo;

    public CheckoutCommandHandler(CartRepository cartRepo, ProductRepository productRepo, PromotionRepository promotionRepo, CheckoutRepository checkoutRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.promotionRepo = promotionRepo;
        this.checkoutRepo = checkoutRepo;
    }

    public Checkout checkout(String accountId) {
        CheckoutCart cart = this.getForCheckoutByAccount(accountId);
        Checkout checkout = cart.checkout();
        this.checkoutRepo.save(checkout);
        this.cartRepo.clear(accountId);
        this.productRepo.saveMany(cart.getProducts());
        return checkout;
    }

    private CheckoutCart getForCheckoutByAccount(String accountId) {
        Cart cart = this.cartRepo.getByAccount(accountId);

        List<LineItem> lineItems = cart.getLineItems();
        if (lineItems.isEmpty())
            throw new IllegalArgumentException("Cart is empty now");

        List<RequestedItem> requestedItems = lineItems.stream()
                .map(this::requestItem)
                .toList();
        return new CheckoutCart(cart.getAccountId(), requestedItems);
    }

    private RequestedItem requestItem(LineItem lineItem) {
        Product product = this.productRepo.getById(lineItem.getProductId())
                .orElseThrow(() -> new RuntimeException("Product does not exist"));

        Promotion promotion = null;
        if (lineItem.getPromotionId() != null)
            promotion = this.promotionRepo.getById(lineItem.getPromotionId())
                    .orElseThrow(() -> new RuntimeException("Promotion does not exist"));

        return new RequestedItem(product, lineItem.getQuantity(), promotion);
    }
}
