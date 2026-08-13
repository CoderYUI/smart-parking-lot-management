package com.smartparking.strategy;

public class CarFeeStrategy implements FeeStrategy {
    @Override
    public double calculateFee(long minutes) {
        // First 30 minutes free, then Rs. 20/hour
        if (minutes <= 30) {
            return 0.0;
        }
        return Math.ceil((minutes - 30) / 60.0) * 20.0;
    }
}
