package com.example.onion.order.infrastructure.persistence;

import com.example.onion.order.infrastructure.persistence.jpa.OrderJpaEntity;
import com.example.onion.order.infrastructure.persistence.jpa.OrderLineJpaEmbeddable;
import com.example.onion.shared.domain.Money;
import com.example.onion.order.domain.Order;
import com.example.onion.order.domain.OrderLine;
import org.springframework.stereotype.Component;

import java.util.Currency;

@Component
public class OrderJpaMapper {

    OrderJpaEntity toEntity(Order order) {
        return new OrderJpaEntity(
                order.id(),
                order.orderNumber(),
                order.customerEmail(),
                order.status(),
                order.placedAt(),
                order.lines().stream()
                        .map(line -> new OrderLineJpaEmbeddable(
                                line.productId(),
                                line.productName(),
                                line.quantity(),
                                line.unitPrice().amount(),
                                line.unitPrice().currency().getCurrencyCode()
                        ))
                        .toList()
        );
    }

    Order toDomain(OrderJpaEntity entity) {
        return Order.restore(
                entity.getId(),
                entity.getOrderNumber(),
                entity.getCustomerEmail(),
                entity.getLines().stream()
                        .map(line -> new OrderLine(
                                line.getProductId(),
                                line.getProductName(),
                                line.getQuantity(),
                                new Money(line.getUnitPriceAmount(), Currency.getInstance(line.getUnitPriceCurrency()))
                        ))
                        .toList(),
                entity.getStatus(),
                entity.getPlacedAt()
        );
    }
}
