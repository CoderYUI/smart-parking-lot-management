package com.smartparking.strategy;

public class BikeFeeStrategy implements FeeStrategy {
    @Override
    public double calculateFee(long minutes) {
        // First 30 minutes free, then Rs. 10/hour (part of hour rounded up)
        if (minutes <= 30) {
            return 0.0;
        }
        return Math.ceil((minutes - 30) / 60.0) * 10.0;
    }
}
