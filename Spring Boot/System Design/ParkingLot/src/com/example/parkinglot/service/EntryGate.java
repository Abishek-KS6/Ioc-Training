package com.example.parkinglot.service;

import com.example.parkinglot.model.Ticket;
import com.example.parkinglot.model.Vehicle;

import java.time.LocalDateTime;

public class EntryGate {
    private final String gateId;
    private final ParkingLot parkingLot;

    public EntryGate(String gateId, ParkingLot parkingLot) {
        this.gateId = gateId;
        this.parkingLot = parkingLot;
    }

    public Ticket processEntry(Vehicle vehicle) {
        return parkingLot.parkVehicle(vehicle);
    }

    public Ticket processEntry(Vehicle vehicle, LocalDateTime entryTime) {
        return parkingLot.parkVehicle(vehicle, entryTime);
    }

    public String getGateId() {
        return gateId;
    }
}
