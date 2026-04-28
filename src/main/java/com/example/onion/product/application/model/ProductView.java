package com.example.onion.product.application.model;

import com.example.onion.product.domain.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductView(UUID id, String name, BigDecimal priceAmount, String currency) {

    public static ProductView from(Product product) {
        return new ProductView(
                product.id(),
                product.name(),
                product.price().amount(),
                product.price().currency().getCurrencyCode()
        );
    }
}
