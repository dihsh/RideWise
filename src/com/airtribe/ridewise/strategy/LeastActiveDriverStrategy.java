package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.List;

/**
 * Strategy implementation that matches the available driver with the fewest completed rides
 * to balance workload among drivers. Ties are broken by distance to rider.
 */
public class LeastActiveDriverStrategy implements RideMatchingStrategy {

    @Override
    public Driver findDriver(Rider rider, List<Driver> drivers) {
        if (rider == null || drivers == null || drivers.isEmpty()) {
            return null;
        }

        Driver selectedDriver = null;
        int minRides = Integer.MAX_VALUE;
        double minDistance = Double.MAX_VALUE;

        for (Driver driver : drivers) {
            if (driver != null && driver.isAvailable()) {
                int ridesCompleted = driver.getTotalRidesCompleted();
                double distance = rider.getLocation().distanceTo(driver.getCurrentLocation());

                if (ridesCompleted < minRides) {
                    minRides = ridesCompleted;
                    minDistance = distance;
                    selectedDriver = driver;
                } else if (ridesCompleted == minRides && distance < minDistance) {
                    minDistance = distance;
                    selectedDriver = driver;
                }
            }
        }

        return selectedDriver;
    }
}
