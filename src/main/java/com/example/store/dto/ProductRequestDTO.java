package com.example.store.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

// FIX #5: Dedicated DTO for incoming product data.
// The API contract is now decoupled from the JPA entity — changing the database schema
// does not automatically break the public API, and only the fields clients should
// provide are exposed.
//
// FIX #1: Validation constraints live here so that @Valid in the controller activates
// them before the data ever reaches the service or database.
// MISTAKE #1 was: @RequestBody Product product with no constraints anywhere.

@Data
public class ProductRequestDTO {

    @NotBlank(message = "Product name is required")
    private String name;

    private String description;

    // FIX #2 (continued): BigDecimal for exact decimal arithmetic in monetary fields.
    // MISTAKE #2 was: private Double price; — floating-point imprecision.
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    private BigDecimal price;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    @NotBlank(message = "Category is required")
    private String category;
}
