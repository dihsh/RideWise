package com.airtribe.ridewise.service;

import com.airtribe.ridewise.exception.InvalidInputException;
import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.exception.RideNotFoundException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.RideStatus;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core Service orchestrating Ride Lifecycle (Request, Driver Assignment, Fare Calculation, Completion, Cancellation).
 * Demonstrates:
 * - Dependency Inversion Principle (DIP): Depends on strategy interfaces, not implementations.
 * - Open-Closed Principle (OCP): Dynamic strategy injection without code mutation.
 * - Law of Demeter: Communicates directly with RiderService, DriverService, and Strategies.
 */
public class RideService {
    private final RiderService riderService;
    private final DriverService driverService;
    private final Map<String, Ride> rideRepository = new ConcurrentHashMap<>();

    private RideMatchingStrategy defaultMatchingStrategy;
    private FareStrategy defaultFareStrategy;

    public RideService(RiderService riderService, DriverService driverService) {
        this(riderService, driverService, new NearestDriverStrategy(), new DefaultFareStrategy());
    }

    public RideService(RiderService riderService,
                       DriverService driverService,
                       RideMatchingStrategy defaultMatchingStrategy,
                       FareStrategy defaultFareStrategy) {
        this.riderService = Objects.requireNonNull(riderService, "RiderService cannot be null");
        this.driverService = Objects.requireNonNull(driverService, "DriverService cannot be null");
        this.defaultMatchingStrategy = Objects.requireNonNull(defaultMatchingStrategy, "Default matching strategy cannot be null");
        this.defaultFareStrategy = Objects.requireNonNull(defaultFareStrategy, "Default fare strategy cannot be null");
    }

    public void setDefaultMatchingStrategy(RideMatchingStrategy matchingStrategy) {
        this.defaultMatchingStrategy = Objects.requireNonNull(matchingStrategy, "Matching strategy cannot be null");
    }

    public void setDefaultFareStrategy(FareStrategy fareStrategy) {
        this.defaultFareStrategy = Objects.requireNonNull(fareStrategy, "Fare strategy cannot be null");
    }

    /**
     * Requests a new ride using default matching strategy.
     */
    public Ride requestRide(String riderId, double distance) {
        return requestRide(riderId, distance, this.defaultMatchingStrategy);
    }

    /**
     * Requests a new ride using a specific RideMatchingStrategy.
     */
    public Ride requestRide(String riderId, double distance, RideMatchingStrategy matchingStrategy) {
        if (riderId == null || riderId.trim().isEmpty()) {
            throw new InvalidInputException("Rider ID must be specified.");
        }
        if (distance <= 0) {
            throw new InvalidInputException("Trip distance must be greater than zero.");
        }

        Rider rider = riderService.getRiderById(riderId)
                .orElseThrow(() -> new InvalidInputException("Rider not found with ID: " + riderId));

        List<Driver> availableDrivers = driverService.getAvailableDrivers();
        if (availableDrivers.isEmpty()) {
            throw new NoDriverAvailableException("No drivers are currently available in the system.");
        }

        RideMatchingStrategy strategyToUse = (matchingStrategy != null) ? matchingStrategy : this.defaultMatchingStrategy;
        Driver assignedDriver = strategyToUse.findDriver(rider, availableDrivers);

        if (assignedDriver == null) {
            throw new NoDriverAvailableException("No suitable driver found matching the strategy criteria.");
        }

        String rideId = IdGenerator.generateRideId();
        Ride ride = new Ride(rideId, rider, distance);
        ride.setDriver(assignedDriver);

        // Mark assigned driver as unavailable for other bookings
        driverService.updateAvailability(assignedDriver.getId(), false);

        rideRepository.put(rideId, ride);
        return ride;
    }

    /**
     * Completes an active ride using default fare strategy.
     */
    public FareReceipt completeRide(String rideId) {
        return completeRide(rideId, this.defaultFareStrategy);
    }

    /**
     * Completes an active ride using a specified FareStrategy.
     */
    public FareReceipt completeRide(String rideId, FareStrategy fareStrategy) {
        Ride ride = getRideById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found with ID: " + rideId));

        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new InvalidInputException("Ride " + rideId + " has already been completed.");
        }
        if (ride.getStatus() == RideStatus.CANCELLED) {
            throw new InvalidInputException("Cannot complete a cancelled ride.");
        }

        FareStrategy strategyToUse = (fareStrategy != null) ? fareStrategy : this.defaultFareStrategy;
        double fareAmount = strategyToUse.calculateFare(ride);

        String receiptId = IdGenerator.generateReceiptId();
        FareReceipt receipt = new FareReceipt(receiptId, rideId, fareAmount, strategyToUse.getStrategyName());

        ride.setFareReceipt(receipt);
        ride.setStatus(RideStatus.COMPLETED);

        // Release driver and update driver statistics
        Driver driver = ride.getDriver();
        if (driver != null) {
            driverService.updateAvailability(driver.getId(), true);
            // Move driver location to rider's drop point (estimated base + distance displacement)
            driver.incrementRidesCompleted();
        }

        return receipt;
    }

    /**
     * Cancels an existing ride.
     */
    public void cancelRide(String rideId) {
        Ride ride = getRideById(rideId)
                .orElseThrow(() -> new RideNotFoundException("Ride not found with ID: " + rideId));

        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new InvalidInputException("Cannot cancel an already completed ride.");
        }
        if (ride.getStatus() == RideStatus.CANCELLED) {
            return;
        }

        ride.setStatus(RideStatus.CANCELLED);
        Driver driver = ride.getDriver();
        if (driver != null) {
            driverService.updateAvailability(driver.getId(), true);
        }
    }

    public Optional<Ride> getRideById(String rideId) {
        if (rideId == null) return Optional.empty();
        return Optional.ofNullable(rideRepository.get(rideId));
    }

    public List<Ride> getAllRides() {
        return Collections.unmodifiableList(new ArrayList<>(rideRepository.values()));
    }
}
