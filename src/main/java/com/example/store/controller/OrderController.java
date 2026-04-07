package com.example.store.controller;

import com.example.store.model.Order;
import com.example.store.model.OrderItem;
import com.example.store.model.Product;
import com.example.store.repository.ProductRepository;
import com.example.store.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

// MISTAKE #5 (continued): Returns JPA entities (Order) directly instead of DTOs.

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // MISTAKE #10: Repository injected directly into a Controller, bypassing the Service layer.
    // Controllers should only interact with Services, never with Repositories.
    // This violates MVC/layered architecture and duplicates data-access logic
    // that should live in OrderService or ProductService.
    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public List<Order> getAllOrders() {
        // MISTAKE #4 (N+1 triggered here): getAllOrders() returns Order entities
        // with lazy-loaded items. Jackson will serialize each order's items list,
        // triggering one additional SQL query per order in the result set.
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(orderService.getOrderById(id));
        } catch (Exception e) {
            // MISTAKE #9 (continued): Generic catch silences the actual cause.
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/customer")
    public List<Order> getOrdersByEmail(@RequestParam String email) {
        return orderService.getOrdersByEmail(email);
    }

    @GetMapping("/status/{status}")
    public List<Order> getOrdersByStatus(@PathVariable String status) {
        return orderService.getOrdersByStatus(status);
    }

    // MISTAKE (Business logic in Controller): Price calculation and status assignment
    // belong in the Service layer. The controller should only handle HTTP concerns
    // (parsing request, returning response). Having this logic here makes it
    // untestable without standing up the full HTTP layer.
    @PostMapping
    public Order createOrder(@RequestBody Order order) {
        double total = 0;

        for (OrderItem item : order.getItems()) {
            // MISTAKE #10 (continued): Accessing ProductRepository directly from the controller.
            Product product = productRepository.findById(item.getProductId()).get();

            item.setUnitPrice(product.getPrice());
            item.setProductName(product.getName());
            item.setOrder(order);

            total += product.getPrice() * item.getQuantity();
        }

        order.setTotalAmount(total);
        // MISTAKE #3 (continued): Hardcoded magic string for status.
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        return orderService.createOrder(order);
    }

    @PatchMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @RequestParam String status) {
        return orderService.updateOrderStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
