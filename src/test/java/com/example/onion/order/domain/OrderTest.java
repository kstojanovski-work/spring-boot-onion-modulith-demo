package com.example.onion.order.domain;

import com.example.onion.shared.domain.DomainException;
import com.example.onion.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final Instant PLACED_AT = Instant.parse("2026-04-24T12:00:00Z");

    @Test
    void placesOrderWithStatusTimestampAndCalculatedTotal() {
        var order = Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 2, Money.eur("42.00")),
                new OrderLine(UUID.randomUUID(), "Refactoring Mug", 1, Money.eur("12.90"))
        ), PLACED_AT);

        assertThat(order.id()).isNotNull();
        assertThat(order.status()).isEqualTo(OrderStatus.PLACED);
        assertThat(order.placedAt()).isEqualTo(PLACED_AT);
        assertThat(order.total().amount()).isEqualByComparingTo("96.90");
    }

    @Test
    void rejectsOrdersWithoutLines() {
        assertThatThrownBy(() -> Order.place("ORD-LEARN01", "learner@example.com", List.of(), PLACED_AT))
                .isInstanceOf(DomainException.class)
                .hasMessage("An order must contain at least one line");
    }

    @Test
    void cancelsAPlacedOrder() {
        var order = Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), PLACED_AT);

        var cancelledOrder = order.cancel();

        assertThat(cancelledOrder.id()).isEqualTo(order.id());
        assertThat(cancelledOrder.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelledOrder.total().amount()).isEqualByComparingTo("42.00");
    }

    @Test
    void rejectsCancellingAnAlreadyCancelledOrder() {
        var order = Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), PLACED_AT).cancel();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(DomainException.class)
                .hasMessage("Order is already cancelled");
    }

    @Test
    void rejectsBlankBusinessIdentifiers() {
        assertThatThrownBy(() -> Order.place(" ", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), PLACED_AT))
                .isInstanceOf(DomainException.class)
                .hasMessage("orderNumber must not be blank");
    }

    @Test
    void protectsItsLinesFromExternalMutation() {
        var originalLines = new java.util.ArrayList<OrderLine>();
        originalLines.add(new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00")));

        var order = Order.place("ORD-LEARN01", "learner@example.com", originalLines, PLACED_AT);
        originalLines.clear();

        assertThat(order.lines()).hasSize(1);
        assertThatThrownBy(() -> order.lines().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
