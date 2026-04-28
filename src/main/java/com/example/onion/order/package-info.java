@org.springframework.modulith.ApplicationModule(
        displayName = "Order",
        allowedDependencies = {
                "product::catalog",
                "shared::domain"
        }
)
package com.example.onion.order;
