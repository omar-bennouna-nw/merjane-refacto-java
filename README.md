### Consignes: 
* Ignorez les migrations BDD
* Ne pas modifier les classes qui ont un commentaire: `// WARN: Should not be changed during the exercise
`
* Pour lancer les tests (depuis le sous-répertoire `api`) :
  * unitaires: `mvnw test`
  * integration: `mvnw integration-test`
  * tous: `mvnw verify`

---

## Refactoring notes

### Request flow

```
OrderController            HTTP only: path variable in, ProcessOrderResponse out
  └─ OrderService          use case, one transaction: load order, handle each product, save it
       └─ ProductOrderHandlerRegistry   picks the handler for the product's type
            ├─ NormalProductHandler     ┐
            ├─ SeasonalProductHandler   ├─ business rules of one product type (strategy pattern)
            └─ ExpirableProductHandler  ┘
                 └─ Product             domain predicates: isInStock, isInSeasonOn, isExpiredOn, ...
ApiExceptionHandler        maps OrderNotFoundException to 404
```

### What changed and why

| Before | After |
| --- | --- |
| The controller held all the business logic, the repositories and a mix of `if/else` on a `String` type | The controller only maps HTTP. `OrderService` orchestrates. One handler per product type holds the rules |
| `ProductService` mixed persistence, notifications and rules, with a dead branch in `handleExpiredProduct` | Handlers only decide and notify. `OrderService` alone persists |
| `type` was a free `String` | `ProductType` enum, stored as the same strings (`@Enumerated(STRING)`), so the schema is unchanged |
| Date checks spread out as `LocalDate.now()` calls | Named predicates on `Product`. Today is read once per order from an injected `Clock`, so tests are deterministic |
| Repositories declared with a `UUID` id while the entities use `Long` | `JpaRepository<Order, Long>` / `JpaRepository<Product, Long>` |
| Field injection, cryptic names (`ps`, `pr`, `or`), `MyController` in package `contollers` | Constructor injection, `OrderController` in `controllers` |
| Unknown order → `NoSuchElementException` → HTTP 500 | `OrderNotFoundException` → HTTP 404 with a message |
| No transaction around the processing | `@Transactional` on the use case |

Adding a new product type takes a new enum value and a new `ProductOrderHandler` bean. No existing class changes (open/closed).

### Behaviour kept as-is (to confirm with the product owner)

The goal was zero regressions, so these existing behaviours are kept on purpose and pinned by tests:

* **SEASONAL:** the season bounds are exclusive. On the start date or the end date, a product that is in stock is not sold. A delay or out-of-stock notification is sent instead.
* **SEASONAL:** a product with stock whose season has not started has its stock set to 0 when restocking would end after the season.
* **SEASONAL:** the delay notification is sent even when `leadTime` is 0, unlike NORMAL products.
* **EXPIRABLE:** a product is expired *on* its expiry date.
* **EXPIRABLE:** an out-of-stock product that is not expired triggers an *expiration* notification rather than a delay notification.

### Tests

* `ProductTest`: domain predicates, including every date boundary.
* `NormalProductHandlerTest`, `SeasonalProductHandlerTest`, `ExpirableProductHandlerTest`: every business scenario of each type.
* `ProductOrderHandlerRegistryTest`: resolution by type, missing or duplicate handlers.
* `OrderServiceTest`: orchestration (handler, then save, for each item), an empty order, an unknown order.
* `OrderControllerIntegrationTests`: an end-to-end mixed order on H2 with a fixed clock, the "season ends before restock" case, and 404 for an unknown order.

