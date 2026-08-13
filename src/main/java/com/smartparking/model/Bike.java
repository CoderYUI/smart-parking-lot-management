package com.smartparking.model;

import com.smartparking.strategy.BikeFeeStrategy;
import com.smartparking.strategy.FeeStrategy;
import java.time.LocalDateTime;

public class Bike extends Vehicle {
    public Bike(String vehicleNumber) {
        super(vehicleNumber, VehicleType.BIKE);
    }

    public Bike(String vehicleNumber, LocalDateTime entryTime) {
        super(vehicleNumber, VehicleType.BIKE, entryTime);
    }

    @Override
    public FeeStrategy getFeeStrategy() {
        return new BikeFeeStrategy();
    }
}
