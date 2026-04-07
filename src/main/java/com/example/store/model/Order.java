package com.example.store.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    private String customerEmail;

    // FIX #3: Using the OrderStatus enum instead of a plain String.
    // The compiler now enforces that only PENDING, PROCESSING, SHIPPED, or CANCELLED
    // can be stored. Typos become compile-time errors, not silent data corruption.
    // @Enumerated(EnumType.STRING) stores the enum name (e.g., "PENDING") in the DB column,
    // making it human-readable and safe to query.
    // MISTAKE #3 was: private String status;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    // FIX #2: BigDecimal for exact monetary arithmetic.
    // MISTAKE #2 was: private Double totalAmount;
    private BigDecimal totalAmount;

    private LocalDateTime createdAt;

    // FIX #4 (entity side): The relationship itself stays the same.
    // The N+1 fix is applied at the repository query level (see OrderRepository).
    // Without the JOIN FETCH query, Jackson serializing this lazy collection
    // triggers one extra SQL query per Order — the classic N+1 problem.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
}
