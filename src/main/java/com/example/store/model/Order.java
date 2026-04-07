package com.example.store.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// MISTAKE #3: Using a plain String for the order status instead of an Enum.
// There is no compile-time enforcement of valid values. A typo like "PENDNG"
// would be silently accepted and stored in the database.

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

    // MISTAKE #3 (continued): Should be an Enum, e.g.: OrderStatus { PENDING, PROCESSING, SHIPPED, CANCELLED }
    private String status;

    // MISTAKE #2 (continued): Double used for monetary amount instead of BigDecimal.
    private Double totalAmount;

    private LocalDateTime createdAt;

    // MISTAKE #4 (N+1 origin): FetchType.LAZY is the default for @OneToMany.
    // When this entity is serialized directly in a REST response (see MISTAKE #5),
    // Jackson will trigger a separate SQL query for each Order's items list —
    // the classic N+1 query problem.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
}
