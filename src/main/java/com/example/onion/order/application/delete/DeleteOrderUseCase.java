package com.example.onion.order.application.delete;

import java.util.UUID;

public interface DeleteOrderUseCase {

    void deleteOrder(UUID orderId);
}
