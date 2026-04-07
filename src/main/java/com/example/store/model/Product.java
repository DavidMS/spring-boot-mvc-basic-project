package com.example.store.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// MISTAKE #1: No input validation annotations (@NotNull, @NotBlank, @Min, etc.)
// Any data, including nulls and negatives, can be persisted without errors.

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    // MISTAKE #2: Using Double (floating-point) for monetary values.
    // Floating-point arithmetic is imprecise. Use BigDecimal instead.
    // Example: 0.1 + 0.2 in Double = 0.30000000000000004
    private Double price;

    private Integer stock;

    private String category;
}
