package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service managing Driver registration, status, and availability.
 * Adheres to Single Responsibility Principle (SRP).
 */
public class DriverService {
    private final Map<String, Driver> driverRepository = new ConcurrentHashMap<>();

    /**
     * Registers a new driver in the system.
     */
    public Driver registerDriver(String name, Location location, VehicleType vehicleType) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver name cannot be empty");
        }
        if (location == null) {
            throw new IllegalArgumentException("Driver location cannot be null");
        }
        String id = IdGenerator.generateDriverId();
        Driver driver = new Driver(id, name.trim(), location, vehicleType);
        driverRepository.put(id, driver);
        return driver;
    }

    /**
     * Retrieves a driver by unique ID.
     */
    public Optional<Driver> getDriverById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(driverRepository.get(id));
    }

    /**
     * Updates driver availability status.
     */
    public void updateAvailability(String driverId, boolean available) {
        Driver driver = driverRepository.get(driverId);
        if (driver != null) {
            driver.setAvailable(available);
        }
    }

    /**
     * Updates driver location.
     */
    public void updateLocation(String driverId, Location newLocation) {
        Driver driver = driverRepository.get(driverId);
        if (driver != null && newLocation != null) {
            driver.setCurrentLocation(newLocation);
        }
    }

    /**
     * Lists all drivers currently available for rides.
     */
    public List<Driver> getAvailableDrivers() {
        return driverRepository.values().stream()
                .filter(Driver::isAvailable)
                .collect(Collectors.toList());
    }

    /**
     * Lists all drivers registered in the system.
     */
    public List<Driver> getAllDrivers() {
        return Collections.unmodifiableList(new ArrayList<>(driverRepository.values()));
    }
}
