package com.example.store.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

// FIX #1: Validation constraints added to every field that must not be null/blank/invalid.
// Spring will enforce these when @Valid is used in the controller, returning 400 Bad Request
// with field-level error messages instead of silently persisting garbage data.
// MISTAKE #1 was: no validation annotations anywhere on this class.

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FIX #1: @NotBlank rejects null, empty string, and whitespace-only values.
    // MISTAKE #1 was: private String name;
    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    // FIX #2: BigDecimal provides exact decimal arithmetic — no floating-point rounding errors.
    // Operations like 0.1 + 0.2 return exactly 0.3, which is critical for financial data.
    // MISTAKE #2 was: private Double price;
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    // FIX #1 (continued): Stock must exist and cannot be negative.
    // MISTAKE #1 was: private Integer stock; with no constraints.
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    @NotBlank(message = "Category is required")
    private String category;
}
