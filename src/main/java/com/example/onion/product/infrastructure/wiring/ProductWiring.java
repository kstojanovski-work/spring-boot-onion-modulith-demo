package com.example.onion.product.infrastructure.wiring;

import com.example.onion.product.application.get.GetProductService;
import com.example.onion.product.application.port.out.LoadProductPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ProductWiring {

    @Bean
    GetProductService getProductService(LoadProductPort loadProductPort) {
        return new GetProductService(loadProductPort);
    }
}
