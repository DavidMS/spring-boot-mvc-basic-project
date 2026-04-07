package com.example.store.service;

import com.example.store.dto.OrderItemRequestDTO;
import com.example.store.dto.OrderItemResponseDTO;
import com.example.store.dto.OrderRequestDTO;
import com.example.store.dto.OrderResponseDTO;
import com.example.store.model.Order;
import com.example.store.model.OrderItem;
import com.example.store.model.OrderStatus;
import com.example.store.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    // FIX #6: Constructor injection for both dependencies.
    // ProductService is injected here (not ProductRepository) to respect the
    // layered architecture — services talk to services or repositories, never to
    // another service's repository.
    // MISTAKE #6 was:
    //   @Autowired private OrderRepository orderRepository;
    // MISTAKE #10 was: ProductRepository injected directly in OrderController.
    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    // FIX #4: Uses findAllWithItems() which applies @EntityGraph, loading all orders
    // and their items in a single SQL JOIN query instead of N+1 separate queries.
    // FIX #5: Returns List<OrderResponseDTO> instead of List<Order> entities.
    // MISTAKE #4 was: return orderRepository.findAll(); — lazy items triggered N extra queries.
    // MISTAKE #5 was: returning Order entities directly, exposing DB structure.
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAllWithItems().stream()
                .map(this::mapToDTO)
                .toList();
    }

    // FIX #7: orElseThrow provides a structured 404 instead of crashing with 500.
    // FIX #5: Returns DTO instead of entity.
    // MISTAKE #7 was: return orderRepository.findById(id).get();
    public OrderResponseDTO getOrderById(Long id) {
        return orderRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found with id: " + id));
    }

    public List<OrderResponseDTO> getOrdersByEmail(String email) {
        return orderRepository.findByCustomerEmail(email).stream()
                .map(this::mapToDTO)
                .toList();
    }

    // FIX #3 (continued): Parameter is OrderStatus enum — invalid values are rejected
    // by Spring's type conversion before this method is even called.
    // MISTAKE #3 was: public List<Order> getOrdersByStatus(String status) — any string accepted.
    public List<OrderResponseDTO> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status).stream()
                .map(this::mapToDTO)
                .toList();
    }

    // FIX (Business logic in Controller): All order creation logic — product lookup,
    // total calculation, status assignment — now lives in the service layer where it
    // belongs. The controller only handles HTTP concerns.
    // FIX #3: Status set using the enum constant, not a magic string literal.
    // FIX #2: Total calculated with BigDecimal arithmetic for exact decimal results.
    // FIX #8: @Transactional ensures that if any product lookup or save fails, the
    // entire operation rolls back — no partial orders are persisted.
    // FIX #10: ProductService is used here, not ProductRepository injected in a controller.
    //
    // MISTAKE (Business logic in Controller) was: the for-loop, total calculation, and
    //   order.setStatus("PENDING") lived inside OrderController.createOrder().
    // MISTAKE #10 was: productRepository.findById(...).get() called from the controller.
    // MISTAKE #3 was: order.setStatus("PENDING") — magic string literal.
    // MISTAKE #2 was: double total = 0; total += product.getPrice() * item.getQuantity();
    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO dto) {
        Order order = new Order();
        order.setCustomerName(dto.getCustomerName());
        order.setCustomerEmail(dto.getCustomerEmail());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequestDTO itemDto : dto.getItems()) {
            var product = productService.getProductEntityById(itemDto.getProductId());

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setQuantity(itemDto.getQuantity());
            item.setUnitPrice(product.getPrice());

            total = total.add(product.getPrice()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantity())));
            items.add(item);
        }

        order.setItems(items);
        order.setTotalAmount(total);

        return mapToDTO(orderRepository.save(order));
    }

    // FIX #3: Accepts OrderStatus enum — no manual string validation needed.
    // FIX #7: orElseThrow instead of .get().
    // MISTAKE #3 was: multiple .equals("PENDING") / .equals("CANCELLED") string checks.
    // MISTAKE #7 was: orderRepository.findById(id).get().
    @Transactional
    public OrderResponseDTO updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found with id: " + id));
        order.setStatus(newStatus);
        return mapToDTO(order);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    // FIX #5: Centralized entity-to-DTO mapping.
    private OrderResponseDTO mapToDTO(Order order) {
        List<OrderItemResponseDTO> itemDTOs = order.getItems().stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                itemDTOs
        );
    }
}
