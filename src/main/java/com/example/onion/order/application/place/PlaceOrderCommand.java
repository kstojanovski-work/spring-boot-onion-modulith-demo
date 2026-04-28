package com.example.onion.order.application.place;

import java.util.List;
import java.util.UUID;

public record PlaceOrderCommand(String customerEmail, List<Item> items) {

    public record Item(UUID productId, int quantity) {
    }
}
