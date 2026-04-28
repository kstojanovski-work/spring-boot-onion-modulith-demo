# Spring Boot Onion Architecture + Modulith Demo

This project is a small shop-ordering API designed to make Onion Architecture easy to see, with Spring Modulith checking the module boundaries.

The important rule is: domain and application code stay in the inner rings and do not depend on Spring MVC, Spring Data JPA, H2, or HTTP. Those technologies live in the outer infrastructure ring.

## What This Demo Shows

- Onion Architecture with domain and application code in the inner rings.
- Spring Modulith application modules with explicit allowed dependencies.
- Named module interfaces for cross-module collaboration.
- Fast use-case tests plus HTTP/JPA integration tests.

## Architecture

```text
order
  web                  <--- inbound HTTP adapter
  application          <--- use cases and outbound ports
  domain               <--- order aggregate and rules
  infrastructure       <--- JPA and number-generator adapters

product
  web                  <--- product HTTP adapter
  application          <--- product queries and catalog API
  domain               <--- product model
  infrastructure       <--- product JPA adapter

shared
  domain               <--- small shared kernel, e.g. Money
```

Spring Modulith sees the top-level packages as application modules:

```text
order    -> may depend on product::catalog and shared::domain
product  -> may depend on shared::domain
shared   -> has no outgoing module dependency
```

The modules are closed by default. Public module APIs are exposed with
`@NamedInterface`, currently `product::catalog` and `shared::domain`.
The module metadata lives in each relevant package's `package-info.java`.
Bootstrap configuration lives in the root package so it does not become a
Spring Modulith application module.

## Package Tour

`order/domain`

Pure order business objects: `Order`, `OrderLine`, and `OrderStatus`. There are no Spring or JPA annotations here.

`order/application/*`

Order use cases. `PlaceOrderService`, `GetOrderService`, `CancelOrderService`, and `DeleteOrderService` each coordinate one use case and depend only on ports.

`product/application/port/in`

Product-facing API used by the order module to look up products without depending on product persistence or product's internal domain model.

`*/application/port/out`

Outbound ports. These describe what the application needs from the outside world: loading products, loading orders, saving orders, deleting orders, and generating order numbers.

`*/web`

Inbound adapters. `OrderController` translates HTTP JSON into an application command; `ProductController` exposes product reads.

`*/infrastructure/persistence`

Outbound adapter. JPA entities and Spring Data repositories translate between database rows and domain objects.

`order/infrastructure/number`

Outbound adapter. Generates order numbers.

`shared/domain`

Small shared kernel for concepts reused across business modules, currently `Money` and `DomainException`.

`*/infrastructure/wiring`

Spring wiring at the outer edge of each business module. This is where Spring
creates application services and injects adapter implementations into their
ports. The root package stays limited to bootstrapping the application.

## Run It

```bash
mvn spring-boot:run
```

Open the browser UI:

```text
http://localhost:8080
```

The UI can:

- create orders
- show created orders in a table
- fetch an order by id
- cancel an order
- delete an order from the database
- fetch seeded products
- show the latest API response

If port `8080` is already in use, start on another port:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=18080
```

Then open:

```text
http://localhost:18080
```

## API Examples

Create an order:

```bash
curl -i -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerEmail": "learner@example.com",
    "items": [
      {
        "productId": "11111111-1111-1111-1111-111111111111",
        "quantity": 2
      }
    ]
  }'
```

The response includes the generated `id`. Use it to fetch the order:

```bash
curl http://localhost:8080/orders/{id}
```

List created orders:

```bash
curl http://localhost:8080/orders
```

Cancel an order:

```bash
curl -i -X POST http://localhost:8080/orders/{id}/cancel
```

This keeps the order in the database and changes its status to `CANCELLED`.

Delete an order:

```bash
curl -i -X DELETE http://localhost:8080/orders/{id}
```

This removes the order from the database. A later `GET /orders/{id}` returns `404`.

Fetch a product:

```bash
curl http://localhost:8080/products/11111111-1111-1111-1111-111111111111
```

## Test It

Run the tests:

```bash
mvn test
```

The test suite includes `ModularityTest`, which calls Spring Modulith's `ApplicationModules.verify()` and fails if the configured module dependencies are violated.

Run the fast unit tests without Spring integration tests:

```bash
mvn test -Dtest='!*IntegrationTest'
```

## Learning Checklist

1. Start with `PlaceOrderService`.
2. Notice that it depends on product's named `ProductCatalog` API and order outbound ports, not repositories or product's domain model.
3. Follow `ProductCatalog` to `ProductPersistenceAdapter`.
4. Notice that JPA entities are not the domain model.
5. Compare `CancelOrderService` with `DeleteOrderService`; one changes domain state, the other removes persistence state.
6. Read the service tests; they test the use cases without Spring.
7. Read the controller integration tests; they test full adapter-to-adapter flows.

## Example Products

The app starts with three H2 products from `src/main/resources/data.sql`:

| Product | ID |
| --- | --- |
| Clean Architecture Book | `11111111-1111-1111-1111-111111111111` |
| Domain-Driven Design Notes | `22222222-2222-2222-2222-222222222222` |
| Refactoring Mug | `33333333-3333-3333-3333-333333333333` |
