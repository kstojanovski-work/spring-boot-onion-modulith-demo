package com.example.onion.order.infrastructure.wiring;

import com.example.onion.order.application.cancel.CancelOrderService;
import com.example.onion.order.application.delete.DeleteOrderService;
import com.example.onion.order.application.get.GetOrderService;
import com.example.onion.order.application.place.PlaceOrderService;
import com.example.onion.order.application.port.out.DeleteOrderPort;
import com.example.onion.order.application.port.out.LoadOrderPort;
import com.example.onion.order.application.port.out.OrderNumberGeneratorPort;
import com.example.onion.order.application.port.out.SaveOrderPort;
import com.example.onion.product.application.port.in.ProductCatalog;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
class OrderWiring {

    @Bean
    PlaceOrderService placeOrderService(
            ProductCatalog productCatalog,
            SaveOrderPort saveOrderPort,
            OrderNumberGeneratorPort orderNumberGeneratorPort,
            Clock clock
    ) {
        return new PlaceOrderService(productCatalog, saveOrderPort, orderNumberGeneratorPort, clock);
    }

    @Bean
    GetOrderService getOrderService(LoadOrderPort loadOrderPort) {
        return new GetOrderService(loadOrderPort);
    }

    @Bean
    CancelOrderService cancelOrderService(LoadOrderPort loadOrderPort, SaveOrderPort saveOrderPort) {
        return new CancelOrderService(loadOrderPort, saveOrderPort);
    }

    @Bean
    DeleteOrderService deleteOrderService(LoadOrderPort loadOrderPort, DeleteOrderPort deleteOrderPort) {
        return new DeleteOrderService(loadOrderPort, deleteOrderPort);
    }

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
