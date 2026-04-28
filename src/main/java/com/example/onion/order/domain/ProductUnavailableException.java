package com.example.onion.order.domain;

import java.util.UUID;

public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(UUID productId) {
        super("Product not found: " + productId);
    }
}
