package com.example.onion.order.web;

import org.hamcrest.Matcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.lang.NonNull;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collection;
import java.util.Objects;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    private static final String JSON = "application/json";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void placesAndFetchesAnOrderThroughHttpAndJpaAdapters() throws Exception {
        String response = mockMvc.perform(post("/orders")
                        .contentType(JSON)
                        .content("""
                                {
                                  "customerEmail": "learner@example.com",
                                  "items": [
                                    {
                                      "productId": "11111111-1111-1111-1111-111111111111",
                                      "quantity": 2
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber", nonNullStringMatcher(startsWith("ORD-"))))
                .andExpect(jsonPath("$.customerEmail").value("learner@example.com"))
                .andExpect(jsonPath("$.totalAmount").value(84.00))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.lines", nonNullCollectionMatcher(hasSize(1))))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String orderId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(get("/orders/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.customerEmail").value("learner@example.com"))
                .andExpect(jsonPath("$.lines[0].productName").value("Clean Architecture Book"));
    }

    @Test
    void cancelsAnOrderThroughHttpAndJpaAdapters() throws Exception {
        String response = mockMvc.perform(post("/orders")
                        .contentType(JSON)
                        .content("""
                                {
                                  "customerEmail": "learner@example.com",
                                  "items": [
                                    {
                                      "productId": "11111111-1111-1111-1111-111111111111",
                                      "quantity": 1
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String orderId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(post("/orders/{orderId}/cancel", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get("/orders/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void deletesAnOrderThroughHttpAndJpaAdapters() throws Exception {
        String response = mockMvc.perform(post("/orders")
                        .contentType(JSON)
                        .content("""
                                {
                                  "customerEmail": "learner@example.com",
                                  "items": [
                                    {
                                      "productId": "11111111-1111-1111-1111-111111111111",
                                      "quantity": 1
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String orderId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(delete("/orders/{orderId}", orderId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/orders/{orderId}", orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ORDER_NOT_FOUND"));
    }

    @Test
    void returnsValidationErrorsForInvalidRequests() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(JSON)
                        .content("""
                                {
                                  "customerEmail": "not-an-email",
                                  "items": [
                                    {
                                      "productId": "11111111-1111-1111-1111-111111111111",
                                      "quantity": 0
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details", nonNullCollectionMatcher(hasSize(2))));
    }

    @Test
    void returnsUnprocessableEntityWhenProductDoesNotExist() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(JSON)
                        .content("""
                                {
                                  "customerEmail": "learner@example.com",
                                  "items": [
                                    {
                                      "productId": "99999999-9999-9999-9999-999999999999",
                                      "quantity": 1
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"));
    }

    @NonNull
    private static Matcher<? super String> nonNullStringMatcher(Matcher<String> matcher) {
        return Objects.requireNonNull(matcher);
    }

    @NonNull
    private static Matcher<? super Collection<? extends Object>> nonNullCollectionMatcher(Matcher<Collection<? extends Object>> matcher) {
        return Objects.requireNonNull(matcher);
    }
}
