package com.example.onion.order.application.delete;

import com.example.onion.order.application.port.out.DeleteOrderPort;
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

class DeleteOrderServiceTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void deletesAnExistingOrderThroughOutputPorts() {
        Order order = order();
        var orders = new InMemoryOrders(order);
        var service = new DeleteOrderService(orders, orders);

        service.deleteOrder(order.id());

        assertThat(orders.deletedOrderId).isEqualTo(order.id());
        assertThat(orders.loadOrder(order.id())).isEmpty();
    }

    @Test
    void rejectsDeletingMissingOrders() {
        var missingOrderId = UUID.randomUUID();
        var service = new DeleteOrderService(new InMemoryOrders(null), orderId -> {
        });

        assertThatThrownBy(() -> service.deleteOrder(missingOrderId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order not found: " + missingOrderId);
    }

    private static Order order() {
        return Order.place("ORD-LEARN01", "learner@example.com", List.of(
                new OrderLine(PRODUCT_ID, "Clean Architecture Book", 1, Money.eur("42.00"))
        ), Instant.parse("2026-04-24T12:00:00Z"));
    }

    private static class InMemoryOrders implements LoadOrderPort, DeleteOrderPort {

        private Order existingOrder;
        private UUID deletedOrderId;

        private InMemoryOrders(Order existingOrder) {
            this.existingOrder = existingOrder;
        }

        @Override
        public Optional<Order> loadOrder(UUID orderId) {
            return Optional.ofNullable(existingOrder)
                    .filter(order -> order.id().equals(orderId));
        }

        @Override
        public List<Order> loadOrders() {
            return existingOrder == null ? List.of() : List.of(existingOrder);
        }

        @Override
        public void deleteOrder(UUID orderId) {
            this.deletedOrderId = orderId;
            this.existingOrder = null;
        }
    }
}
