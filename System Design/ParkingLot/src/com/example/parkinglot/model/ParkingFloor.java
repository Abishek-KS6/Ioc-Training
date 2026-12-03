package com.example.parkinglot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ParkingFloor {
    private final int floorNumber;
    private final List<ParkingSpot> spots = new ArrayList<>();

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public void addSpot(ParkingSpot spot) {
        spots.add(spot);
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public List<ParkingSpot> getSpots() {
        return Collections.unmodifiableList(spots);
    }

    public Map<SpotType, Long> getAvailabilitySummary() {
        Map<SpotType, Long> summary = new EnumMap<>(SpotType.class);
        for (SpotType type : SpotType.values()) {
            long count = spots.stream()
                    .filter(s -> s.getSpotType() == type && s.isAvailable())
                    .count();
            summary.put(type, count);
        }
        return summary;
    }
}
