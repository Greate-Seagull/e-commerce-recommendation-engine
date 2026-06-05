package com.uit.web_server.product.infrastructure.event;

import com.uit.web_server.product.application.command.ProductCommandHandler;
import com.uit.web_server.product.domain.ProductRemoved;
import com.uit.web_server.product.domain.ProductSubmitted;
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
