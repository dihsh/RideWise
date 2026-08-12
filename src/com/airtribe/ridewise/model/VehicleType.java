package com.airtribe.ridewise.model;

/**
 * Vehicle types available in RideWise with base fare rate per kilometer.
 */
public enum VehicleType {
    BIKE(10.0, "Bike"),
    AUTO(15.0, "Auto-Rickshaw"),
    CAR(25.0, "Cab / Car");

    private final double baseRatePerKm;
    private final String displayName;

    VehicleType(double baseRatePerKm, String displayName) {
        this.baseRatePerKm = baseRatePerKm;
        this.displayName = displayName;
    }

    public double getBaseRatePerKm() {
        return baseRatePerKm;
    }

    public String getDisplayName() {
        return displayName;
    }
}
