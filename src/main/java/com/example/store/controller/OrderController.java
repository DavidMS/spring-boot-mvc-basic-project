package com.example.store.controller;

import com.example.store.dto.OrderRequestDTO;
import com.example.store.dto.OrderResponseDTO;
import com.example.store.model.OrderStatus;
import com.example.store.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// FIX #5: Controller now works exclusively with DTOs.
// MISTAKE #5 was: returned Order (JPA entity) directly in every method.

// FIX #10: ProductRepository is completely removed from this controller.
// All product-related logic is handled inside OrderService.
// MISTAKE #10 was:
//   @Autowired
//   private ProductRepository productRepository;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    // FIX #6: Constructor injection.
    // MISTAKE #6 was:
    //   @Autowired
    //   private OrderService orderService;
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // FIX #4: getAllOrders() now delegates to a service method that uses the
    // @EntityGraph query, loading all items in a single SQL JOIN.
    // MISTAKE #4 was: returning orderService.getAllOrders() which called findAll()
    // and then Jackson triggered one extra query per order for the lazy items list.
    @GetMapping
    public List<OrderResponseDTO> getAllOrders() {
        return orderService.getAllOrders();
    }

    // FIX #9: No try/catch — GlobalExceptionHandler handles ResponseStatusException.
    // MISTAKE #9 was:
    //   try { return ResponseEntity.ok(orderService.getOrderById(id)); }
    //   catch (Exception e) { return ResponseEntity.notFound().build(); }
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/customer")
    public List<OrderResponseDTO> getOrdersByEmail(@RequestParam String email) {
        return orderService.getOrdersByEmail(email);
    }

    // FIX #3: Spring automatically converts the path variable String to OrderStatus enum.
    // If an invalid value is passed (e.g., /status/PENDNG), Spring returns 400 Bad Request
    // before the method is called — no manual string validation required.
    // MISTAKE #3 was: @PathVariable String status passed through to the service unchanged,
    // with no enforcement that it was a valid status value.
    @GetMapping("/status/{status}")
    public List<OrderResponseDTO> getOrdersByStatus(@PathVariable OrderStatus status) {
        return orderService.getOrdersByStatus(status);
    }

    // FIX (Business logic in Controller): The controller now only handles HTTP concerns.
    // Product lookup, price calculation, and status assignment moved to OrderService.
    // FIX #1: @Valid enforces constraints on OrderRequestDTO before the service is called.
    // FIX #10: No ProductRepository here — OrderService handles it internally.
    //
    // MISTAKE (Business logic in Controller) was:
    //   double total = 0;
    //   for (OrderItem item : order.getItems()) {
    //       Product product = productRepository.findById(item.getProductId()).get(); // MISTAKE #10
    //       item.setUnitPrice(product.getPrice());
    //       item.setProductName(product.getName());
    //       item.setOrder(order);
    //       total += product.getPrice() * item.getQuantity();              // MISTAKE #2
    //   }
    //   order.setTotalAmount(total);
    //   order.setStatus("PENDING");                                         // MISTAKE #3
    //   order.setCreatedAt(LocalDateTime.now());
    @PostMapping
    public OrderResponseDTO createOrder(@Valid @RequestBody OrderRequestDTO dto) {
        return orderService.createOrder(dto);
    }

    // FIX #3: Parameter is OrderStatus enum, not String — invalid values are rejected
    // at the framework level with a 400 response.
    // FIX #9: No try/catch needed.
    // MISTAKE #3 was: @RequestParam String status passed to a method that manually
    // compared against hardcoded string literals "PENDING", "PROCESSING", etc.
    @PatchMapping("/{id}/status")
    public OrderResponseDTO updateStatus(@PathVariable Long id,
                                         @RequestParam OrderStatus status) {
        return orderService.updateOrderStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
