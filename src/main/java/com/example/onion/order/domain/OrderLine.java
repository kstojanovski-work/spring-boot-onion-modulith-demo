package com.example.onion.order.domain;

import com.example.onion.shared.domain.Money;

import java.util.Objects;
import java.util.UUID;

public record OrderLine(UUID productId, String productName, int quantity, Money unitPrice) {

    public OrderLine {
        Objects.requireNonNull(productId, "productId must not be null");
        Objects.requireNonNull(productName, "productName must not be null");
        Objects.requireNonNull(unitPrice, "unitPrice must not be null");
        if (productName.isBlank()) {
            throw new IllegalArgumentException("productName must not be blank");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
    }

    public Money subtotal() {
        return unitPrice.multiply(quantity);
    }
}
