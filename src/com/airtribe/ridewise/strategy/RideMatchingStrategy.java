package com.airtribe.ridewise.strategy;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Rider;

import java.util.List;

/**
 * Strategy interface for driver allocation algorithms.
 * Follows Interface Segregation Principle (ISP) and Strategy Pattern.
 */
public interface RideMatchingStrategy {
    /**
     * Matches a rider with a suitable driver from candidate drivers list.
     *
     * @param rider   The rider requesting a ride
     * @param drivers List of candidate drivers
     * @return Selected Driver, or null if no matching driver found
     */
    Driver findDriver(Rider rider, List<Driver> drivers);
}
