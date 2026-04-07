package com.example.store.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore
    private Order order;

    private Long productId;

    private String productName;

    private Integer quantity;

    // FIX #2: BigDecimal instead of Double for the unit price.
    // Monetary values stored with floating-point types accumulate rounding errors
    // that compound across calculations (e.g., subtotals, taxes, totals).
    // MISTAKE #2 was: private Double unitPrice;
    private BigDecimal unitPrice;
}
