package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.VehicleType;

/**
 * Standard fare calculation strategy based on base booking fee + distance * vehicle rate per km.
 */
public class DefaultFareStrategy implements FareStrategy {
    private static final double BASE_BOOKING_FEE = 30.0;

    @Override
    public double calculateFare(Ride ride) {
        if (ride == null) {
            return 0.0;
        }

        double distance = ride.getDistance();
        VehicleType vehicleType = (ride.getDriver() != null) ? ride.getDriver().getVehicleType() : VehicleType.CAR;
        double ratePerKm = vehicleType.getBaseRatePerKm();

        return BASE_BOOKING_FEE + (distance * ratePerKm);
    }

    @Override
    public String getStrategyName() {
        return "Default Standard Fare";
    }
}
