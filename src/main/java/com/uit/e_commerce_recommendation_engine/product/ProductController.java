package com.uit.e_commerce_recommendation_engine.product;

import com.uit.e_commerce_recommendation_engine.account.presentation.utility.CurrentAccount;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductCommandHandler commandHandler;
    private final MapstructProductMapper mapper;

    public ProductController(ProductCommandHandler commandHandler, MapstructProductMapper mapper) {
        this.commandHandler = commandHandler;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity submit(@CurrentAccount String accountId, @RequestBody ProductCreation request) {
        Product product = this.commandHandler.submit(accountId, request);
        CompleteProduct complete = this.mapper.toComplete(product);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(complete.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(complete);
    }

    @PatchMapping("/{productId}")
    public ResponseEntity update(@PathVariable String productId, @RequestBody ProductModification request) {
        Product product = this.commandHandler.update(productId, request);
        ProductModification modification = this.mapper.toModification(product);

        return ResponseEntity.ok().body(modification);
    }
}
