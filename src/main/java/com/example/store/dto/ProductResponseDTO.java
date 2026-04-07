package com.example.store.dto;

import java.math.BigDecimal;

// FIX #5: Dedicated response DTO for product data.
// Only the fields the client needs are included. Internal JPA fields (@Id generation
// strategy, lazy collections, etc.) are never leaked to the API consumer.
// Using a Java record makes this immutable and concise.
//
// MISTAKE #5 was: controllers returned the Product JPA entity directly.

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,   // FIX #2: BigDecimal instead of Double
        Integer stock,
        String category
) {}
