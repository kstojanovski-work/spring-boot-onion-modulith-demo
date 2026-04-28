package com.example.onion.order.application.get;

import com.example.onion.order.application.model.OrderView;
import com.example.onion.order.application.port.out.LoadOrderPort;
import com.example.onion.order.domain.OrderNotFoundException;
import com.example.onion.order.domain.Order;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class GetOrderService implements GetOrderQuery {

    private final LoadOrderPort loadOrderPort;

    public GetOrderService(LoadOrderPort loadOrderPort) {
        this.loadOrderPort = loadOrderPort;
    }

    @Override
    public OrderView getOrder(UUID orderId) {
        return loadOrderPort.loadOrder(orderId)
                .map(OrderView::from)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Override
    public List<OrderView> getOrders() {
        return loadOrderPort.loadOrders().stream()
                .sorted(Comparator.comparing(Order::placedAt).reversed())
                .map(OrderView::from)
                .toList();
    }
}
