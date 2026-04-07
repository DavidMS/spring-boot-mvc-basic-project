package com.example.store.dto;

import com.example.store.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// FIX #5 (continued): Response DTO for orders.
// FIX #2 (continued): totalAmount is BigDecimal.
// FIX #3 (continued): status is the OrderStatus enum — strongly typed.

public record OrderResponseDTO(
        Long id,
        String customerName,
        String customerEmail,
        OrderStatus status,          // FIX #3: was String in the entity
        BigDecimal totalAmount,      // FIX #2: was Double in the entity
        LocalDateTime createdAt,
        List<OrderItemResponseDTO> items
) {}
