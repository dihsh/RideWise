package com.airtribe.ridewise.model;

import java.util.Objects;

/**
 * Domain Entity representing a Driver in the system.
 */
public class Driver {
    private final String id;
    private String name;
    private Location currentLocation;
    private boolean available;
    private VehicleType vehicleType;
    private int totalRidesCompleted;

    public Driver(String id, String name, Location currentLocation, VehicleType vehicleType) {
        this.id = Objects.requireNonNull(id, "Driver ID cannot be null");
        this.name = Objects.requireNonNull(name, "Driver name cannot be null");
        this.currentLocation = Objects.requireNonNull(currentLocation, "Current location cannot be null");
        this.vehicleType = vehicleType != null ? vehicleType : VehicleType.CAR;
        this.available = true;
        this.totalRidesCompleted = 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public int getTotalRidesCompleted() {
        return totalRidesCompleted;
    }

    public void incrementRidesCompleted() {
        this.totalRidesCompleted++;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Driver driver = (Driver) o;
        return Objects.equals(id, driver.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Driver{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", currentLocation=" + currentLocation +
                ", available=" + available +
                ", vehicleType=" + vehicleType +
                ", totalRidesCompleted=" + totalRidesCompleted +
                '}';
    }
}
