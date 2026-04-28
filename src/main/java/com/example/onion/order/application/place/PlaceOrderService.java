package com.example.onion.order.application.place;

import com.example.onion.order.application.model.OrderView;
import com.example.onion.order.application.port.out.OrderNumberGeneratorPort;
import com.example.onion.order.application.port.out.SaveOrderPort;
import com.example.onion.order.domain.Order;
import com.example.onion.order.domain.OrderLine;
import com.example.onion.order.domain.ProductUnavailableException;
import com.example.onion.product.application.port.in.CatalogProduct;
import com.example.onion.product.application.port.in.ProductCatalog;
import com.example.onion.shared.domain.DomainException;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class PlaceOrderService implements PlaceOrderUseCase {

    private final ProductCatalog productCatalog;
    private final SaveOrderPort saveOrderPort;
    private final OrderNumberGeneratorPort orderNumberGeneratorPort;
    private final Clock clock;

    public PlaceOrderService(
            ProductCatalog productCatalog,
            SaveOrderPort saveOrderPort,
            OrderNumberGeneratorPort orderNumberGeneratorPort,
            Clock clock
    ) {
        this.productCatalog = productCatalog;
        this.saveOrderPort = saveOrderPort;
        this.orderNumberGeneratorPort = orderNumberGeneratorPort;
        this.clock = clock;
    }

    @Override
    public OrderView placeOrder(PlaceOrderCommand command) {
        validate(command);

        List<OrderLine> lines = command.items().stream()
                .map(this::toOrderLine)
                .toList();

        Order order = Order.place(
                orderNumberGeneratorPort.nextOrderNumber(),
                command.customerEmail(),
                lines,
                Instant.now(clock)
        );

        return OrderView.from(saveOrderPort.saveOrder(order));
    }

    private OrderLine toOrderLine(PlaceOrderCommand.Item item) {
        CatalogProduct product = productCatalog.findProduct(item.productId())
                .orElseThrow(() -> new ProductUnavailableException(item.productId()));

        return new OrderLine(product.id(), product.name(), item.quantity(), product.price());
    }

    private static void validate(PlaceOrderCommand command) {
        if (command == null) {
            throw new DomainException("command must not be null");
        }
        if (command.items() == null || command.items().isEmpty()) {
            throw new DomainException("An order must contain at least one item");
        }
    }
}
