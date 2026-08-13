package com.smartparking.exception;

public class ParkingFullException extends Exception {
    public ParkingFullException(String vehicleType) {
        super("No slots available for vehicle type: " + vehicleType);
    }
}
