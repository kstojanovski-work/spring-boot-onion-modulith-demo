package com.example.onion.order.application.get;

import com.example.onion.order.application.model.OrderView;

import java.util.List;
import java.util.UUID;

public interface GetOrderQuery {

    OrderView getOrder(UUID orderId);

    List<OrderView> getOrders();
}
