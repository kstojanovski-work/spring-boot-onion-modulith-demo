package com.example.onion.order.application.cancel;

import com.example.onion.order.application.model.OrderView;

import java.util.UUID;

public interface CancelOrderUseCase {

    OrderView cancelOrder(UUID orderId);
}
