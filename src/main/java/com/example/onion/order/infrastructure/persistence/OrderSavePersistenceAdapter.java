package com.example.onion.order.infrastructure.persistence;

import com.example.onion.order.application.port.out.SaveOrderPort;
import com.example.onion.order.infrastructure.persistence.jpa.SpringDataOrderRepository;
import com.example.onion.order.domain.Order;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
class OrderSavePersistenceAdapter implements SaveOrderPort {

    private final SpringDataOrderRepository repository;
    private final OrderJpaMapper mapper;

    OrderSavePersistenceAdapter(SpringDataOrderRepository repository, OrderJpaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Order saveOrder(Order order) {
        return mapper.toDomain(repository.save(Objects.requireNonNull(
                mapper.toEntity(Objects.requireNonNull(order, "order must not be null")),
                "mapped order entity must not be null"
        )));
    }
}
