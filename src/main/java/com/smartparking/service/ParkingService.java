package com.smartparking.service;

import com.smartparking.dao.ParkingDAO;
import com.smartparking.exception.ParkingFullException;
import com.smartparking.model.ParkingRecord;
import com.smartparking.model.Vehicle;
import com.smartparking.strategy.FeeStrategy;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParkingService {
    private final ParkingDAO parkingDAO;
    // Map to track active vehicles in memory: vehicleNumber -> Vehicle
    private final Map<String, Vehicle> activeParkings;

    public ParkingService() {
        this.parkingDAO = new ParkingDAO();
        this.activeParkings = new HashMap<>();
    }

    public ParkingService(ParkingDAO parkingDAO) {
        this.parkingDAO = parkingDAO;
        this.activeParkings = new HashMap<>();
    }

    /**
     * Parks a vehicle into an available slot matching its type.
     * @param vehicle The vehicle to park
     * @return Assigned slot number
     * @throws ParkingFullException if no empty slot is available for the vehicle type
     * @throws SQLException if a database error occurs
     */
    public synchronized String parkVehicle(Vehicle vehicle) throws ParkingFullException, SQLException {
        if (activeParkings.containsKey(vehicle.getVehicleNumber())) {
            throw new IllegalArgumentException("Vehicle " + vehicle.getVehicleNumber() + " is already parked!");
        }

        String availableSlot = parkingDAO.findAvailableSlot(vehicle.getType().name());
        if (availableSlot == null) {
            throw new ParkingFullException(vehicle.getType().name());
        }

        // Occupy slot in database
        parkingDAO.updateSlotStatus(availableSlot, "OCCUPIED");

        vehicle.setAssignedSlot(availableSlot);
        activeParkings.put(vehicle.getVehicleNumber(), vehicle);

        return availableSlot;
    }

    /**
     * Unparks a vehicle, calculates the fee based on duration and vehicle strategy, and logs record.
     * @param vehicleNumber License plate of the exiting vehicle
     * @param exitTime Exit timestamp
     * @return Completed ParkingRecord
     * @throws SQLException if a database error occurs
     */
    public synchronized ParkingRecord unparkVehicle(String vehicleNumber, LocalDateTime exitTime) throws SQLException {
        Vehicle vehicle = activeParkings.get(vehicleNumber);
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle with number " + vehicleNumber + " not found in active parking!");
        }

        // Calculate duration using DateTime API
        Duration duration = Duration.between(vehicle.getEntryTime(), exitTime);
        long minutes = Math.max(1, duration.toMinutes());

        // Strategy Pattern: get strategy based on vehicle type
        FeeStrategy feeStrategy = vehicle.getFeeStrategy();
        double fee = feeStrategy.calculateFee(minutes);

        // Create completion record
        ParkingRecord record = new ParkingRecord(
                vehicle.getVehicleNumber(),
                vehicle.getType().name(),
                vehicle.getAssignedSlot(),
                vehicle.getEntryTime(),
                exitTime,
                fee
        );

        // Save record to DB
        parkingDAO.saveRecord(record);

        // Release slot in DB
        parkingDAO.updateSlotStatus(vehicle.getAssignedSlot(), "EMPTY");

        // Remove from active list
        activeParkings.remove(vehicleNumber);

        return record;
    }

    /**
     * Overloaded method to exit vehicle at current time.
     */
    public ParkingRecord unparkVehicle(String vehicleNumber) throws SQLException {
        return unparkVehicle(vehicleNumber, LocalDateTime.now());
    }

    /**
     * Retrieves all parking slots and their status from DB.
     */
    public List<String> getSlotStatuses() throws SQLException {
        return parkingDAO.getAllSlots();
    }

    /**
     * Seeds initial slots if DB table is empty.
     */
    public void seedSlots() throws SQLException {
        parkingDAO.seedDefaultSlotsIfEmpty();
    }

    public Map<String, Vehicle> getActiveParkings() {
        return activeParkings;
    }
}
