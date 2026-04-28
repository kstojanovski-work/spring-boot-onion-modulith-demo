package com.example.onion.order.application.model;

import com.example.onion.order.domain.Order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderView(
        UUID id,
        String orderNumber,
        String customerEmail,
        String status,
        BigDecimal totalAmount,
        String currency,
        Instant placedAt,
        List<Line> lines
) {

    public static OrderView from(Order order) {
        return new OrderView(
                order.id(),
                order.orderNumber(),
                order.customerEmail(),
                order.status().name(),
                order.total().amount(),
                order.total().currency().getCurrencyCode(),
                order.placedAt(),
                order.lines().stream()
                        .map(line -> new Line(
                                line.productId(),
                                line.productName(),
                                line.quantity(),
                                line.unitPrice().amount(),
                                line.subtotal().amount()
                        ))
                        .toList()
        );
    }

    public record Line(UUID productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
    }
}
