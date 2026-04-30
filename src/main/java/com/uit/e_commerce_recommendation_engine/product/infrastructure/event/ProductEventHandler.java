package com.uit.e_commerce_recommendation_engine.product.infrastructure.event;

import com.uit.e_commerce_recommendation_engine.product.application.command.ProductCommandHandler;
import com.uit.e_commerce_recommendation_engine.product.domain.ProductRemoved;
import com.uit.e_commerce_recommendation_engine.product.domain.ProductSubmitted;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ProductEventHandler {
    private final ProductCommandHandler commandHandler;

    public ProductEventHandler(ProductCommandHandler commandHandler) {
        this.commandHandler = commandHandler;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void ingest(ProductSubmitted event) {
        commandHandler.ingest(event.getId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async
    public void delete(ProductRemoved event) {
        this.commandHandler.removeEmbedding(event.getId());
    }
}
