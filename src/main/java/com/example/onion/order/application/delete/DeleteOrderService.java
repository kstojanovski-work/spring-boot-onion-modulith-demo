package com.example.onion.order.application.delete;

import com.example.onion.order.application.port.out.DeleteOrderPort;
import com.example.onion.order.application.port.out.LoadOrderPort;
import com.example.onion.order.domain.OrderNotFoundException;

import java.util.UUID;

public class DeleteOrderService implements DeleteOrderUseCase {

    private final LoadOrderPort loadOrderPort;
    private final DeleteOrderPort deleteOrderPort;

    public DeleteOrderService(LoadOrderPort loadOrderPort, DeleteOrderPort deleteOrderPort) {
        this.loadOrderPort = loadOrderPort;
        this.deleteOrderPort = deleteOrderPort;
    }

    @Override
    public void deleteOrder(UUID orderId) {
        if (loadOrderPort.loadOrder(orderId).isEmpty()) {
            throw new OrderNotFoundException(orderId);
        }

        deleteOrderPort.deleteOrder(orderId);
    }
}
