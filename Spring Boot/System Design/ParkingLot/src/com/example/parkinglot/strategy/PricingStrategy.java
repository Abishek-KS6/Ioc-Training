package com.example.parkinglot.strategy;

import com.example.parkinglot.model.Ticket;

import java.time.LocalDateTime;

public interface PricingStrategy {
    double calculateFee(Ticket ticket, LocalDateTime exitTime);
}
