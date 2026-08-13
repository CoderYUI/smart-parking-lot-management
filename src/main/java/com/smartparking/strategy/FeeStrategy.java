package com.smartparking.strategy;

public interface FeeStrategy {
    /**
     * Calculates the parking fee based on elapsed duration in minutes.
     * @param minutes Total duration spent in parking lot
     * @return Calculated fee amount
     */
    double calculateFee(long minutes);
}
