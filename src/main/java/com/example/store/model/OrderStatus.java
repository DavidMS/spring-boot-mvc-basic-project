package com.example.store.model;

// FIX #3: Replacing the plain String status field with a proper Enum.
// The compiler now enforces that only valid values are used. A typo like "PENDNG"
// becomes a compile-time error instead of silently corrupting data.
//
// MISTAKE #3 was: private String status; in Order.java — any string was accepted.

public enum OrderStatus {
    PENDING,
    PROCESSING,
    SHIPPED,
    CANCELLED
}
