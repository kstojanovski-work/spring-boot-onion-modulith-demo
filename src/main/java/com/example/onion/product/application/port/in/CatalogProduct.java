package com.example.onion.product.application.port.in;

import com.example.onion.shared.domain.Money;

import java.util.UUID;

public record CatalogProduct(UUID id, String name, Money price) {
}
