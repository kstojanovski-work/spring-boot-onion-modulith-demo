package com.example.onion.order.application.get;

import com.example.onion.order.application.port.out.LoadOrderPort;
import com.example.onion.order.domain.OrderNotFoundException;
import com.example.onion.shared.domain.Money;
import com.example.onion.order.domain.Order;
import com.example.onion.order.domain.OrderLine;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetOrderServiceTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void loadsAnExistingOrderThroughAnOutputPort() {
        Order order = order();
        LoadOrderPort orders = new StubOrders(List.of(order));
        var service = new GetOrderService(orders);

        var loadedOrder = service.getOrder(order.id());

        assertThat(loadedOrder.id()).isEqualTo(order.id());
        assertThat(loadedOrder.orderNumber()).isEqualTo("ORD-LEARN01");
        assertThat(loadedOrder.totalAmount()).isEqualByComparingTo("42.00");
    }

    @Test
    void rejectsMissingOrders() {
        var missingOrderId = UUID.randomUUID();
        var service = new GetOrderService(new StubOrders(List.of()));

        assertThatThrownBy(() -> service.getOrder(missingOrderId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order not found: " + missingOrderId);
    }

    @Test
    void listsOrdersNewestFirst() {
        Order olderOrder = order();
        Order newerOrder = Order.place("ORD-LEARN02", "newer@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-24T13:00:00Z"));
        var service = new GetOrderService(new StubOrders(List.of(olderOrder, newerOrder)));

        var orders = service.getOrders();

        assertThat(orders).extracting("orderNumber")
                .containsExactly("ORD-LEARN02", "ORD-LEARN01");
    }

    private static Order order() {
        return Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-24T12:00:00Z"));
    }

    private record StubOrders(List<Order> orders) implements LoadOrderPort {

        @Override
        public Optional<Order> loadOrder(UUID orderId) {
            return orders.stream()
                    .filter(order -> order.id().equals(orderId))
                    .findFirst();
        }

        @Override
        public List<Order> loadOrders() {
            return orders;
        }
    }
}
