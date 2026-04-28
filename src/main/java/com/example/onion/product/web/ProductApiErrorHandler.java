package com.example.onion.product.web;

import com.example.onion.product.domain.ProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
class ProductApiErrorHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    ApiError handle(ProductNotFoundException exception) {
        return ApiError.of("PRODUCT_NOT_FOUND", exception.getMessage());
    }

    record ApiError(Instant timestamp, String code, String message, List<String> details) {

        static ApiError of(String code, String message) {
            return new ApiError(Instant.now(), code, message, List.of());
        }
    }
}
