package com.example.store.dto;

import java.math.BigDecimal;

// FIX #5 (continued): Response DTO for order items.
// FIX #2 (continued): unitPrice is BigDecimal — no floating-point precision issues.

public record OrderItemResponseDTO(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice   // FIX #2: was Double in the entity
) {}
