package com.example.parkinglot.service;

import com.example.parkinglot.model.*;
import com.example.parkinglot.strategy.HourlyPricingStrategy;
import com.example.parkinglot.strategy.NearestFirstAllocationStrategy;
import com.example.parkinglot.strategy.PricingStrategy;
import com.example.parkinglot.strategy.SpotAllocationStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingLot {

    private static volatile ParkingLot instance;

    private final String name;
    private final List<ParkingFloor> floors = new ArrayList<>();
    private final Map<String, Ticket> activeTickets = new ConcurrentHashMap<>();
    private final AtomicInteger ticketCounter = new AtomicInteger(1000);
    private final ReentrantLock lock = new ReentrantLock();

    private SpotAllocationStrategy allocationStrategy;
    private PricingStrategy pricingStrategy;

    private ParkingLot(String name) {
        this.name = name;
        this.allocationStrategy = new NearestFirstAllocationStrategy();
        this.pricingStrategy = new HourlyPricingStrategy();
    }

    public static ParkingLot getInstance(String name) {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot(name);
                }
            }
        }
        return instance;
    }

    public static void resetInstance() {
        synchronized (ParkingLot.class) {
            instance = null;
        }
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public void setAllocationStrategy(SpotAllocationStrategy allocationStrategy) {
        this.allocationStrategy = allocationStrategy;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        return parkVehicle(vehicle, LocalDateTime.now());
    }

    public Ticket parkVehicle(Vehicle vehicle, LocalDateTime entryTime) {
        lock.lock();
        try {
            boolean alreadyParked = activeTickets.values().stream()
                    .anyMatch(t -> t.getVehicle().getLicensePlate().equals(vehicle.getLicensePlate()));
            if (alreadyParked) {
                throw new IllegalStateException("Vehicle " + vehicle.getLicensePlate() + " is already parked.");
            }

            ParkingSpot spot = allocationStrategy.findSpot(floors, vehicle.getType())
                    .orElseThrow(() -> new IllegalStateException("Parking lot is full for " + vehicle.getType()));

            spot.assignVehicle(vehicle);
            String ticketId = "TKT-" + ticketCounter.incrementAndGet();
            Ticket ticket = new Ticket(ticketId, vehicle, spot, entryTime);
            activeTickets.put(ticketId, ticket);
            return ticket;
        } finally {
            lock.unlock();
        }
    }

    public PaymentReceipt unparkVehicle(String ticketId, PaymentMethod paymentMethod, LocalDateTime exitTime) {
        lock.lock();
        try {
            Ticket ticket = activeTickets.remove(ticketId);
            if (ticket == null) {
                throw new IllegalArgumentException("Invalid or already closed ticket: " + ticketId);
            }
            if (exitTime.isBefore(ticket.getEntryTime())) {
                activeTickets.put(ticketId, ticket);
                throw new IllegalArgumentException("Exit time cannot be before entry time.");
            }

            double fee = pricingStrategy.calculateFee(ticket, exitTime);
            ticket.getSpot().removeVehicle();
            ticket.markPaid(exitTime, fee);

            return new PaymentReceipt(
                    ticket.getTicketId(),
                    ticket.getVehicle().getLicensePlate(),
                    ticket.getSpot().getSpotId(),
                    fee,
                    paymentMethod,
                    exitTime
            );
        } finally {
            lock.unlock();
        }
    }

    public List<ParkingFloor> getFloors() {
        return Collections.unmodifiableList(floors);
    }

    public String getName() {
        return name;
    }

    public int getActiveTicketCount() {
        return activeTickets.size();
    }

    public String getDisplayBoard() {
        StringBuilder sb = new StringBuilder("=== ").append(name).append(" Availability ===\n");
        for (ParkingFloor floor : floors) {
            sb.append("Floor ").append(floor.getFloorNumber()).append(": ")
                    .append(floor.getAvailabilitySummary()).append("\n");
        }
        return sb.toString();
    }
}
