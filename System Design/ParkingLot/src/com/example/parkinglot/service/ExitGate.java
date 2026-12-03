package com.example.parkinglot.service;

import com.example.parkinglot.model.PaymentMethod;
import com.example.parkinglot.model.PaymentReceipt;

import java.time.LocalDateTime;

public class ExitGate {
    private final String gateId;
    private final ParkingLot parkingLot;

    public ExitGate(String gateId, ParkingLot parkingLot) {
        this.gateId = gateId;
        this.parkingLot = parkingLot;
    }

    public PaymentReceipt processExit(String ticketId, PaymentMethod paymentMethod) {
        return parkingLot.unparkVehicle(ticketId, paymentMethod, LocalDateTime.now());
    }

    public PaymentReceipt processExit(String ticketId, PaymentMethod paymentMethod, LocalDateTime exitTime) {
        return parkingLot.unparkVehicle(ticketId, paymentMethod, exitTime);
    }

    public String getGateId() {
        return gateId;
    }
}
