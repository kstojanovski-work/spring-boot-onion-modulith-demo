package com.example.onion.product.application.port.in;

import java.util.Optional;
import java.util.UUID;

public interface ProductCatalog {

    Optional<CatalogProduct> findProduct(UUID productId);
}
