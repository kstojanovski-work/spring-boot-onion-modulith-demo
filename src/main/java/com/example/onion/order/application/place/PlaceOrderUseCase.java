package com.example.onion.order.application.place;

import com.example.onion.order.application.model.OrderView;

public interface PlaceOrderUseCase {

    OrderView placeOrder(PlaceOrderCommand command);
}
