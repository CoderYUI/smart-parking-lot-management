package com.smartparking.model;

import com.smartparking.strategy.FeeStrategy;
import java.time.LocalDateTime;

public abstract class Vehicle {
    private String vehicleNumber;
    private VehicleType type;
    private LocalDateTime entryTime;
    private String assignedSlot;

    public Vehicle(String vehicleNumber, VehicleType type) {
        this.vehicleNumber = vehicleNumber;
        this.type = type;
        this.entryTime = LocalDateTime.now();
    }

    public Vehicle(String vehicleNumber, VehicleType type, LocalDateTime entryTime) {
        this.vehicleNumber = vehicleNumber;
        this.type = type;
        this.entryTime = entryTime;
    }

    public abstract FeeStrategy getFeeStrategy();

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public VehicleType getType() {
        return type;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public String getAssignedSlot() {
        return assignedSlot;
    }

    public void setAssignedSlot(String assignedSlot) {
        this.assignedSlot = assignedSlot;
    }

    @Override
    public String toString() {
        return type + " [" + vehicleNumber + "] entered at " + entryTime;
    }
}
