package com.example.onion.product.infrastructure.persistence;

import com.example.onion.product.application.port.in.CatalogProduct;
import com.example.onion.product.application.port.in.ProductCatalog;
import com.example.onion.product.application.port.out.LoadProductPort;
import com.example.onion.product.domain.Product;
import com.example.onion.product.infrastructure.persistence.jpa.ProductJpaEntity;
import com.example.onion.product.infrastructure.persistence.jpa.SpringDataProductRepository;
import com.example.onion.shared.domain.Money;
import org.springframework.stereotype.Component;

import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
class ProductPersistenceAdapter implements ProductCatalog, LoadProductPort {

    private final SpringDataProductRepository repository;

    ProductPersistenceAdapter(SpringDataProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<CatalogProduct> findProduct(UUID productId) {
        return loadProduct(productId)
                .map(product -> new CatalogProduct(product.id(), product.name(), product.price()));
    }

    @Override
    public Optional<Product> loadProduct(UUID productId) {
        return repository.findById(Objects.requireNonNull(productId, "productId must not be null"))
                .map(this::toDomain);
    }

    private Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                new Money(entity.getPriceAmount(), Currency.getInstance(entity.getPriceCurrency()))
        );
    }
}
