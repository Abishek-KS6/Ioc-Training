package com.example.parkinglot.model;

public class ParkingSpot {
    private final String spotId;
    private final int floorNumber;
    private final SpotType spotType;
    private Vehicle currentVehicle;

    public ParkingSpot(String spotId, int floorNumber, SpotType spotType) {
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.spotType = spotType;
    }

    public boolean isAvailable() {
        return currentVehicle == null;
    }

    public boolean canFit(VehicleType vehicleType) {
        return switch (vehicleType) {
            case MOTORCYCLE -> true;
            case CAR -> spotType == SpotType.COMPACT || spotType == SpotType.LARGE;
            case TRUCK -> spotType == SpotType.LARGE;
        };
    }

    public void assignVehicle(Vehicle vehicle) {
        if (!isAvailable()) {
            throw new IllegalStateException("Spot " + spotId + " is already occupied.");
        }
        if (!canFit(vehicle.getType())) {
            throw new IllegalArgumentException(vehicle + " cannot fit in " + spotType + " spot " + spotId);
        }
        this.currentVehicle = vehicle;
    }

    public Vehicle removeVehicle() {
        Vehicle removed = this.currentVehicle;
        this.currentVehicle = null;
        return removed;
    }

    public String getSpotId() {
        return spotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public Vehicle getCurrentVehicle() {
        return currentVehicle;
    }
}
