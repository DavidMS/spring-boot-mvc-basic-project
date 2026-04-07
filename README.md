# Spring Boot Store — MVC Architecture Example

A basic REST API for an online store built with Spring Boot, Spring Data JPA, and an H2 in-memory database.
This project is intentionally written **as an AI code generator might produce it** — functional, but containing common mistakes.
It is designed to be used as a teaching resource in an AI-assisted development course.

---

## Tech Stack

| Layer      | Technology                        |
|------------|-----------------------------------|
| Language   | Java 17                           |
| Framework  | Spring Boot 3.2                   |
| Persistence| Spring Data JPA + Hibernate       |
| Database   | H2 (in-memory)                    |
| Build      | Maven                             |
| Utilities  | Lombok                            |

---

## Project Structure (MVC)

```
src/main/java/com/example/store/
├── controller/          ← HTTP layer: receives requests, returns responses
│   ├── ProductController.java
│   └── OrderController.java
├── service/             ← Business logic layer
│   ├── ProductService.java
│   └── OrderService.java
├── repository/          ← Data access layer (Spring Data JPA)
│   ├── ProductRepository.java
│   └── OrderRepository.java
└── model/               ← Domain entities (JPA)
    ├── Product.java
    ├── Order.java
    └── OrderItem.java
```

---

## Running the Application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.
The H2 console is available at `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:storedb`, user: `sa`, no password).

---

## API Endpoints

### Products

| Method | Endpoint                          | Description                  |
|--------|-----------------------------------|------------------------------|
| GET    | `/api/products`                   | List all products             |
| GET    | `/api/products/{id}`              | Get product by ID             |
| GET    | `/api/products/available`         | List products with stock > 0  |
| GET    | `/api/products/category/{cat}`    | List products by category     |
| POST   | `/api/products`                   | Create a new product          |
| PUT    | `/api/products/{id}`              | Update a product              |
| DELETE | `/api/products/{id}`              | Delete a product              |

### Orders

| Method | Endpoint                          | Description                  |
|--------|-----------------------------------|------------------------------|
| GET    | `/api/orders`                     | List all orders               |
| GET    | `/api/orders/{id}`                | Get order by ID               |
| GET    | `/api/orders/customer?email=...`  | Get orders by customer email  |
| GET    | `/api/orders/status/{status}`     | Get orders by status          |
| POST   | `/api/orders`                     | Create a new order            |
| PATCH  | `/api/orders/{id}/status`         | Update order status           |
| DELETE | `/api/orders/{id}`                | Delete an order               |

---

## Intentional Mistakes (Course Material)

The following mistakes were deliberately introduced into the code. They represent patterns commonly found in AI-generated code. Each is marked with a comment in the source.

---

### Mistake #1 — No Input Validation

**Where:** `Product.java`, `ProductController.java`, `OrderController.java`

**Problem:**
No `@NotNull`, `@NotBlank`, `@Min`, or `@Valid` annotations are used anywhere.
This means a client can create a product with `null` name, negative price, or empty fields,
and Hibernate will silently persist it.

**Correct approach:**
```java
// In Product.java
@NotBlank(message = "Name is required")
private String name;

@Min(value = 0, message = "Price must be non-negative")
private BigDecimal price;

// In ProductController.java
public Product createProduct(@Valid @RequestBody Product product) { ... }
```

---

### Mistake #2 — `Double` for Monetary Values

**Where:** `Product.java` (`price`), `Order.java` (`totalAmount`), `OrderItem.java` (`unitPrice`)

**Problem:**
`Double` and `double` use IEEE 754 floating-point arithmetic, which cannot represent many
decimal fractions exactly. Accumulating floating-point errors in financial calculations leads
to incorrect results (e.g., `0.1 + 0.2 == 0.30000000000000004`).

**Correct approach:**
```java
// Use BigDecimal for all monetary fields
private BigDecimal price;

// Use scale and rounding mode explicitly
BigDecimal total = price.multiply(BigDecimal.valueOf(quantity))
                        .setScale(2, RoundingMode.HALF_UP);
```

---

### Mistake #3 — `String` for Status Instead of `Enum`

**Where:** `Order.java` (`status`), `OrderService.java`, `OrderController.java`

**Problem:**
Using a plain `String` field for `status` provides no compile-time safety.
A typo like `"PENDNG"` or `"cancelled"` is silently accepted and stored.
Status validation is done manually with string comparisons (`"PENDING".equals(...)`),
which is fragile and scattered across the codebase.

**Correct approach:**
```java
public enum OrderStatus {
    PENDING, PROCESSING, SHIPPED, CANCELLED
}

// In Order.java
@Enumerated(EnumType.STRING)
private OrderStatus status;
```

---

### Mistake #4 — N+1 Query Problem

**Where:** `Order.java` (`@OneToMany` with lazy fetch), `OrderController.java` (`GET /api/orders`)

**Problem:**
`GET /api/orders` fetches all orders with one SQL query. However, because `items` is
`FetchType.LAZY` (the default for `@OneToMany`), Jackson triggers a separate SQL query
for each order when serializing the `items` field. For N orders, this results in N+1 queries:
1 query for orders + 1 query per order for its items.

Enable SQL logging (`spring.jpa.show-sql=true`) and call `GET /api/orders` after creating
some orders to observe multiple `SELECT` statements.

**Correct approach:**
```java
// In OrderRepository.java
@Query("SELECT o FROM Order o LEFT JOIN FETCH o.items")
List<Order> findAllWithItems();

// Or use @EntityGraph
@EntityGraph(attributePaths = "items")
List<Order> findAll();
```

---

### Mistake #5 — Direct Entity Exposure (No DTOs)

**Where:** `ProductController.java`, `OrderController.java`

**Problem:**
REST endpoints return JPA entity objects directly. This tightly couples the API contract
to the database schema — any change to the entity (adding a field, changing a type)
immediately changes the public API. It can also leak internal fields, cause
serialization issues with lazy-loaded associations, and make it harder to evolve
the API independently of the database.

**Correct approach:**
Create separate DTO (Data Transfer Object) classes for request and response payloads:
```java
// ProductResponseDTO.java — only exposes what the client needs
public record ProductResponseDTO(Long id, String name, BigDecimal price, Integer stock) {}

// In ProductController
public ProductResponseDTO getProductById(@PathVariable Long id) {
    Product product = productService.getProductById(id);
    return new ProductResponseDTO(product.getId(), product.getName(), product.getPrice(), product.getStock());
}
```

---

### Mistake #6 — Field Injection Instead of Constructor Injection

**Where:** `ProductService.java`, `OrderService.java`, `ProductController.java`, `OrderController.java`

**Problem:**
`@Autowired` on private fields works at runtime but has drawbacks:
- Dependencies are hidden (not visible from the constructor signature).
- Fields cannot be `final`, so they are mutable.
- Unit tests must use Spring's test context or reflection to inject mocks,
  instead of simply calling the constructor.

**Correct approach:**
```java
@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Spring auto-detects the single constructor — @Autowired not needed.
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
}
```

---

### Mistake #7 — `Optional.get()` Without `isPresent()` Check

**Where:** `ProductService.getProductById()`, `ProductService.updateProduct()`,
`ProductService.decrementStock()`, `OrderService.getOrderById()`, `OrderService.updateOrderStatus()`

**Problem:**
Calling `Optional.get()` directly throws `java.util.NoSuchElementException` if the value
is absent. This results in an unhandled 500 Internal Server Error instead of a meaningful 404.

**Correct approach:**
```java
public Product getProductById(Long id) {
    return productRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Product not found with id: " + id));
}
```
Pair this with a `@ControllerAdvice` for centralized exception handling.

---

### Mistake #8 — Missing `@Transactional` on Write Operations

**Where:** `ProductService.updateProduct()`, `ProductService.decrementStock()`

**Problem:**
Methods that read and then write data in multiple steps (read → modify → save) should run
within a single transaction. Without `@Transactional`, if the process crashes between steps,
data can be left in an inconsistent state. Spring Data's `save()` wraps itself in a transaction,
but it does not include the preceding `findById()` call in the same unit of work.

**Correct approach:**
```java
@Transactional
public Product updateProduct(Long id, Product updatedProduct) {
    Product existing = productRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    existing.setName(updatedProduct.getName());
    // ...
    return existing; // No explicit save() needed within a @Transactional method
}
```

---

### Mistake #9 — Overly Broad Exception Handling

**Where:** `ProductController.getProductById()`, `OrderController.getOrderById()`

**Problem:**
`catch (Exception e)` catches every possible exception — including programming errors,
null pointers, and database failures — and maps them all to 404. This hides bugs and makes
debugging extremely difficult.

**Correct approach:**
Catch only the expected exception, or better yet, use a `@ControllerAdvice`:
```java
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleNotFound(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
    }
}
```

---

### Mistake #10 — Repository Injected Directly in a Controller

**Where:** `OrderController.java` (`ProductRepository productRepository`)

**Problem:**
The controller accesses `ProductRepository` directly, bypassing the service layer.
This breaks the MVC layered architecture: Controllers should only call Services,
and Services own the interaction with Repositories. Bypassing the service layer
duplicates business logic, makes it untestable in isolation, and creates hidden
cross-cutting concerns.

**Correct approach:**
Move all product lookups inside `OrderService`, which in turn calls `ProductService`
or `ProductRepository` through the correct layer.

---

## Summary Table

| # | Mistake                              | File(s)                                  | Risk                        |
|---|--------------------------------------|------------------------------------------|-----------------------------|
| 1 | No input validation                  | `Product.java`, controllers              | Invalid data persisted      |
| 2 | `Double` for monetary values         | `Product`, `Order`, `OrderItem`          | Precision errors             |
| 3 | `String` status instead of `Enum`    | `Order.java`, `OrderService`             | Invalid state, typos         |
| 4 | N+1 query problem                    | `Order.java`, `OrderController`          | Performance degradation      |
| 5 | No DTO layer (direct entity exposure)| Both controllers                         | Coupling, security           |
| 6 | Field injection (`@Autowired`)       | All services and controllers             | Testability, mutability      |
| 7 | `Optional.get()` without check       | `ProductService`, `OrderService`         | 500 instead of 404           |
| 8 | Missing `@Transactional`             | `ProductService`                         | Partial updates, data inconsistency |
| 9 | Generic `catch (Exception e)`        | Both controllers                         | Hidden bugs, misleading errors|
|10 | Repository injected in Controller    | `OrderController`                        | Architecture violation       |
