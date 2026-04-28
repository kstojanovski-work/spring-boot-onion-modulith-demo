package com.example.onion.product.domain;

import com.example.onion.shared.domain.Money;

import java.util.Objects;
import java.util.UUID;

public record Product(UUID id, String name, Money price) {

    public Product {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(price, "price must not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
    }
}
