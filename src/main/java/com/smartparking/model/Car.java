package com.smartparking.model;

import com.smartparking.strategy.CarFeeStrategy;
import com.smartparking.strategy.FeeStrategy;
import java.time.LocalDateTime;

public class Car extends Vehicle {
    public Car(String vehicleNumber) {
        super(vehicleNumber, VehicleType.CAR);
    }

    public Car(String vehicleNumber, LocalDateTime entryTime) {
        super(vehicleNumber, VehicleType.CAR, entryTime);
    }

    @Override
    public FeeStrategy getFeeStrategy() {
        return new CarFeeStrategy();
    }
}
