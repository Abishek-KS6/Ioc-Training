package com.example.parkinglot.strategy;

import com.example.parkinglot.model.ParkingFloor;
import com.example.parkinglot.model.ParkingSpot;
import com.example.parkinglot.model.VehicleType;

import java.util.List;
import java.util.Optional;

public interface SpotAllocationStrategy {
    Optional<ParkingSpot> findSpot(List<ParkingFloor> floors, VehicleType vehicleType);
}
