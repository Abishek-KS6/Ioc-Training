package com.example.parkinglot.strategy;

import com.example.parkinglot.model.Ticket;
import com.example.parkinglot.model.VehicleType;

import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyPricingStrategy implements PricingStrategy {

    @Override
    public double calculateFee(Ticket ticket, LocalDateTime exitTime) {
        long minutes = Math.max(1, Duration.between(ticket.getEntryTime(), exitTime).toMinutes());
        long billedHours = (long) Math.ceil(minutes / 60.0);
        double hourlyRate = rateFor(ticket.getVehicle().getType());
        return billedHours * hourlyRate;
    }

    private double rateFor(VehicleType type) {
        return switch (type) {
            case MOTORCYCLE -> 10.0;
            case CAR -> 20.0;
            case TRUCK -> 40.0;
        };
    }
}
