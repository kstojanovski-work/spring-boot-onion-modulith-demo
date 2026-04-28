package com.example.onion.order.application.place;

import com.example.onion.order.application.port.out.OrderNumberGeneratorPort;
import com.example.onion.order.application.port.out.SaveOrderPort;
import com.example.onion.order.domain.ProductUnavailableException;
import com.example.onion.product.application.port.in.CatalogProduct;
import com.example.onion.product.application.port.in.ProductCatalog;
import com.example.onion.order.domain.Order;
import com.example.onion.shared.domain.DomainException;
import com.example.onion.shared.domain.Money;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlaceOrderServiceTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-04-24T12:00:00Z"), ZoneOffset.UTC);

    private final InMemoryOrderSaver orders = new InMemoryOrderSaver();
    private final ProductCatalog products = productId -> Optional.ofNullable(Map.of(
            PRODUCT_ID, new CatalogProduct(PRODUCT_ID, "Clean Architecture Book", Money.eur("42.00"))
    ).get(productId));
    private final OrderNumberGeneratorPort orderNumbers = () -> "ORD-LEARN01";
    private final PlaceOrderService service = new PlaceOrderService(products, orders, orderNumbers, FIXED_CLOCK);

    @Test
    void placesAnOrderByLoadingProductsThroughAnOutputPort() {
        var command = new PlaceOrderCommand("learner@example.com", java.util.List.of(
                new PlaceOrderCommand.Item(PRODUCT_ID, 2)
        ));

        var order = service.placeOrder(command);

        assertThat(order.orderNumber()).isEqualTo("ORD-LEARN01");
        assertThat(order.customerEmail()).isEqualTo("learner@example.com");
        assertThat(order.totalAmount()).isEqualByComparingTo("84.00");
        assertThat(order.lines()).hasSize(1);
        assertThat(orders.savedOrder).isNotNull();
    }

    @Test
    void rejectsUnknownProductsBeforeSavingTheOrder() {
        var command = new PlaceOrderCommand("learner@example.com", java.util.List.of(
                new PlaceOrderCommand.Item(UUID.randomUUID(), 1)
        ));

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(ProductUnavailableException.class);

        assertThat(orders.savedOrder).isNull();
    }

    @Test
    void rejectsEmptyOrdersBeforeLoadingProducts() {
        var command = new PlaceOrderCommand("learner@example.com", java.util.List.of());

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(DomainException.class)
                .hasMessage("An order must contain at least one item");

        assertThat(orders.savedOrder).isNull();
    }

    @Test
    void rejectsInvalidQuantitiesBeforeSavingTheOrder() {
        var command = new PlaceOrderCommand("learner@example.com", java.util.List.of(
                new PlaceOrderCommand.Item(PRODUCT_ID, 0)
        ));

        assertThatThrownBy(() -> service.placeOrder(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("quantity must be greater than zero");

        assertThat(orders.savedOrder).isNull();
    }

    private static class InMemoryOrderSaver implements SaveOrderPort {

        private Order savedOrder;

        @Override
        public Order saveOrder(Order order) {
            this.savedOrder = order;
            return order;
        }
    }
}
