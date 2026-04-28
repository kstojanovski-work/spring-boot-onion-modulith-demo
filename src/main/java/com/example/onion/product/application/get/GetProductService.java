package com.example.onion.product.application.get;

import com.example.onion.product.application.model.ProductView;
import com.example.onion.product.application.port.out.LoadProductPort;
import com.example.onion.product.domain.ProductNotFoundException;

import java.util.UUID;

public class GetProductService implements GetProductQuery {

    private final LoadProductPort loadProductPort;

    public GetProductService(LoadProductPort loadProductPort) {
        this.loadProductPort = loadProductPort;
    }

    @Override
    public ProductView getProduct(UUID productId) {
        return loadProductPort.loadProduct(productId)
                .map(ProductView::from)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }
}
