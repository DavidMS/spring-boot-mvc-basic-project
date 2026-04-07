package com.example.store.repository;

import com.example.store.model.Order;
import com.example.store.model.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // FIX #4: @EntityGraph eagerly loads the 'items' collection in the same query
    // that fetches the list of orders. This collapses what was N+1 queries (1 for
    // orders + 1 per order for items) into a single SQL JOIN.
    // MISTAKE #4 was: orderRepository.findAll() returning lazy-loaded Orders, causing
    // Jackson to trigger a separate query per order during JSON serialization.
    @EntityGraph(attributePaths = "items")
    @Query("SELECT DISTINCT o FROM Order o")
    List<Order> findAllWithItems();

    // FIX #3 (continued): Method signature uses OrderStatus enum instead of String.
    // Spring Data JPA automatically handles the enum-to-column mapping.
    // MISTAKE #3 was: List<Order> findByStatus(String status);
    List<Order> findByStatus(OrderStatus status);

    List<Order> findByCustomerEmail(String customerEmail);
}
