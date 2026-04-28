package com.example.onion.order.web;

import com.example.onion.order.application.cancel.CancelOrderUseCase;
import com.example.onion.order.application.delete.DeleteOrderUseCase;
import com.example.onion.order.application.get.GetOrderQuery;
import com.example.onion.order.application.model.OrderView;
import com.example.onion.order.application.place.PlaceOrderCommand;
import com.example.onion.order.application.place.PlaceOrderUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final GetOrderQuery getOrderQuery;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final DeleteOrderUseCase deleteOrderUseCase;

    OrderController(
            PlaceOrderUseCase placeOrderUseCase,
            GetOrderQuery getOrderQuery,
            CancelOrderUseCase cancelOrderUseCase,
            DeleteOrderUseCase deleteOrderUseCase
    ) {
        this.placeOrderUseCase = placeOrderUseCase;
        this.getOrderQuery = getOrderQuery;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.deleteOrderUseCase = deleteOrderUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderView placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        return placeOrderUseCase.placeOrder(request.toCommand());
    }

    @GetMapping("/{orderId}")
    OrderView getOrder(@PathVariable UUID orderId) {
        return getOrderQuery.getOrder(orderId);
    }

    @GetMapping
    List<OrderView> getOrders() {
        return getOrderQuery.getOrders();
    }

    @PostMapping("/{orderId}/cancel")
    OrderView cancelOrder(@PathVariable UUID orderId) {
        return cancelOrderUseCase.cancelOrder(orderId);
    }

    @DeleteMapping("/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteOrder(@PathVariable UUID orderId) {
        deleteOrderUseCase.deleteOrder(orderId);
    }

    record PlaceOrderRequest(
            @Email @NotNull String customerEmail,
            @NotEmpty List<@Valid ItemRequest> items
    ) {

        PlaceOrderCommand toCommand() {
            return new PlaceOrderCommand(
                    customerEmail,
                    items.stream()
                            .map(item -> new PlaceOrderCommand.Item(item.productId(), item.quantity()))
                            .toList()
            );
        }
    }

    record ItemRequest(@NotNull UUID productId, @Min(1) int quantity) {
    }
}
