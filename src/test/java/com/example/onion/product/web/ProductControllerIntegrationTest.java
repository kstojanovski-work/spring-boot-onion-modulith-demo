package com.example.onion.product.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fetchesASeededProductThroughHttpAndJpaAdapters() throws Exception {
        mockMvc.perform(get("/products/{productId}", "11111111-1111-1111-1111-111111111111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("11111111-1111-1111-1111-111111111111"))
                .andExpect(jsonPath("$.name").value("Clean Architecture Book"))
                .andExpect(jsonPath("$.priceAmount").value(42.00))
                .andExpect(jsonPath("$.currency").value("EUR"));
    }

    @Test
    void returnsUnprocessableEntityForUnknownProducts() throws Exception {
        mockMvc.perform(get("/products/{productId}", "99999999-9999-9999-9999-999999999999"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }
}
