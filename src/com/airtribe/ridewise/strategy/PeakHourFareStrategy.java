package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;

/**
 * Dynamic surge pricing strategy for peak demand hours (1.5x multiplier on default fare).
 */
public class PeakHourFareStrategy implements FareStrategy {
    private final double surgeMultiplier;
    private final DefaultFareStrategy baseStrategy;

    public PeakHourFareStrategy() {
        this(1.5);
    }

    public PeakHourFareStrategy(double surgeMultiplier) {
        this.surgeMultiplier = surgeMultiplier;
        this.baseStrategy = new DefaultFareStrategy();
    }

    @Override
    public double calculateFare(Ride ride) {
        double baseFare = baseStrategy.calculateFare(ride);
        return baseFare * surgeMultiplier;
    }

    @Override
    public String getStrategyName() {
        return String.format("Peak Hour Surge (%.1fx)", surgeMultiplier);
    }
}
