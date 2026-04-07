# Spring Boot Store — MVC Architecture Example

A basic REST API for an online store built with Spring Boot, Spring Data JPA, and an H2 in-memory database.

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

