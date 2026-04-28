package com.example.onion.order.infrastructure.number;

import com.example.onion.order.application.port.out.OrderNumberGeneratorPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidOrderNumberGenerator implements OrderNumberGeneratorPort {

    @Override
    public String nextOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
