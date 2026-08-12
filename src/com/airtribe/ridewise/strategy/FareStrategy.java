package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Strategy interface for pricing algorithms.
 * Follows Interface Segregation Principle (ISP) and Open-Closed Principle (OCP).
 */
public interface FareStrategy {
    /**
     * Calculates the total fare for a ride.
     *
     * @param ride The ride object containing distance, rider, driver, and vehicle details.
     * @return Total calculated fare amount.
     */
    double calculateFare(Ride ride);

    /**
     * Name of the pricing strategy for display on receipts.
     */
    String getStrategyName();
}
