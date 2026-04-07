package com.example.store.repository;

import com.example.store.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// MISTAKE #4 (N+1 fix missing): The correct approach would be to add a JPQL query
// with JOIN FETCH to load orders and their items in a single SQL query:
//
//   @Query("SELECT o FROM Order o JOIN FETCH o.items WHERE o.customerEmail = :email")
//   List<Order> findByCustomerEmailWithItems(@Param("email") String email);
//
// Without it, every access to order.getItems() fires an additional query.

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerEmail(String customerEmail);

    List<Order> findByStatus(String status);
}
