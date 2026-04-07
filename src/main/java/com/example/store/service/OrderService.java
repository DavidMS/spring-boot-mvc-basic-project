package com.example.store.service;

import com.example.store.model.Order;
import com.example.store.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    // MISTAKE #6 (continued): Field injection instead of constructor injection.
    @Autowired
    private OrderRepository orderRepository;

    // MISTAKE #4 (N+1 query problem):
    // This method fetches all orders with a single query. However, when the
    // controller returns List<Order> as a JSON response, Jackson serializes each
    // order's 'items' collection. Since FetchType.LAZY is the default for @OneToMany,
    // each access fires a NEW SQL query — one per order — resulting in N+1 queries
    // total (1 for the order list + N for items).
    // The fix: use a JPQL JOIN FETCH query in the repository, or @EntityGraph.
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        // MISTAKE #7 (continued): Optional.get() without isPresent() check.
        return orderRepository.findById(id).get();
    }

    public List<Order> getOrdersByEmail(String email) {
        return orderRepository.findByCustomerEmail(email);
    }

    public List<Order> getOrdersByStatus(String status) {
        // MISTAKE #3 (continued): Accepting raw String for status comparison.
        // No validation that 'status' is a valid value. Typos pass silently.
        return orderRepository.findByStatus(status);
    }

    public Order createOrder(Order order) {
        return orderRepository.save(order);
    }

    public Order updateOrderStatus(Long id, String newStatus) {
        // MISTAKE #3 (continued): Hardcoded magic strings for status values.
        // If the string changes in one place, others remain inconsistent.
        if (!newStatus.equals("PENDING") && !newStatus.equals("PROCESSING")
                && !newStatus.equals("SHIPPED") && !newStatus.equals("CANCELLED")) {
            throw new IllegalArgumentException("Invalid status: " + newStatus);
        }
        Order order = orderRepository.findById(id).get();
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
