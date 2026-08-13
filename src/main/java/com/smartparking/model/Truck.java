package com.smartparking.model;

import com.smartparking.strategy.FeeStrategy;
import com.smartparking.strategy.TruckFeeStrategy;
import java.time.LocalDateTime;

public class Truck extends Vehicle {
    public Truck(String vehicleNumber) {
        super(vehicleNumber, VehicleType.TRUCK);
    }

    public Truck(String vehicleNumber, LocalDateTime entryTime) {
        super(vehicleNumber, VehicleType.TRUCK, entryTime);
    }

    @Override
    public FeeStrategy getFeeStrategy() {
        return new TruckFeeStrategy();
    }
}
