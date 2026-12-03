package com.example.parkinglot.strategy;

import com.example.parkinglot.model.ParkingFloor;
import com.example.parkinglot.model.ParkingSpot;
import com.example.parkinglot.model.SpotType;
import com.example.parkinglot.model.VehicleType;

import java.util.List;
import java.util.Optional;

/**
 * Allocates the nearest available spot (lowest floor first),
 * preferring the smallest spot type that fits the vehicle.
 */
public class NearestFirstAllocationStrategy implements SpotAllocationStrategy {

    @Override
    public Optional<ParkingSpot> findSpot(List<ParkingFloor> floors, VehicleType vehicleType) {
        List<SpotType> preferredTypes = preferredOrder(vehicleType);
        for (ParkingFloor floor : floors) {
            for (SpotType preferred : preferredTypes) {
                Optional<ParkingSpot> match = floor.getSpots().stream()
                        .filter(spot -> spot.isAvailable() && spot.getSpotType() == preferred)
                        .findFirst();
                if (match.isPresent()) {
                    return match;
                }
            }
        }
        return Optional.empty();
    }

    private List<SpotType> preferredOrder(VehicleType vehicleType) {
        return switch (vehicleType) {
            case MOTORCYCLE -> List.of(SpotType.MOTORCYCLE, SpotType.COMPACT, SpotType.LARGE);
            case CAR -> List.of(SpotType.COMPACT, SpotType.LARGE);
            case TRUCK -> List.of(SpotType.LARGE);
        };
    }
}
