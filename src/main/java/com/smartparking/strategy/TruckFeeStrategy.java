package com.smartparking.strategy;

public class TruckFeeStrategy implements FeeStrategy {
    @Override
    public double calculateFee(long minutes) {
        // First 30 minutes free, then Rs. 40/hour
        if (minutes <= 30) {
            return 0.0;
        }
        return Math.ceil((minutes - 30) / 60.0) * 40.0;
    }
}
