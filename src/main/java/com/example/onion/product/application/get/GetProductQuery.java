package com.example.onion.product.application.get;

import com.example.onion.product.application.model.ProductView;

import java.util.UUID;

public interface GetProductQuery {

    ProductView getProduct(UUID productId);
}
