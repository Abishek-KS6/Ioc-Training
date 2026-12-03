package com.example.parkinglot.model;

import java.time.LocalDateTime;

public record PaymentReceipt(
        String ticketId,
        String licensePlate,
        String spotId,
        double amount,
        PaymentMethod method,
        LocalDateTime paidAt
) {
}
