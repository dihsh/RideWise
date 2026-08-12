package com.airtribe.ridewise.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain Entity representing a Ride lifecycle in RideWise.
 */
public class Ride {
    private final String id;
    private final Rider rider;
    private Driver driver;
    private final double distance;
    private RideStatus status;
    private FareReceipt fareReceipt;
    private final LocalDateTime requestedAt;
    private LocalDateTime completedAt;

    public Ride(String id, Rider rider, double distance) {
        this.id = Objects.requireNonNull(id, "Ride ID cannot be null");
        this.rider = Objects.requireNonNull(rider, "Rider cannot be null");
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance must be greater than zero");
        }
        this.distance = distance;
        this.status = RideStatus.REQUESTED;
        this.requestedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Rider getRider() {
        return rider;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
        if (driver != null) {
            this.status = RideStatus.ASSIGNED;
        }
    }

    public double getDistance() {
        return distance;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
        if (status == RideStatus.COMPLETED) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public FareReceipt getFareReceipt() {
        return fareReceipt;
    }

    public void setFareReceipt(FareReceipt fareReceipt) {
        this.fareReceipt = fareReceipt;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ride ride = (Ride) o;
        return Objects.equals(id, ride.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        String driverInfo = (driver != null) ? driver.getName() + " (" + driver.getId() + ")" : "Unassigned";
        String fareInfo = (fareReceipt != null) ? String.format("₹%.2f", fareReceipt.getAmount()) : "Pending";
        return String.format("Ride [ID: %s | Rider: %s | Driver: %s | Distance: %.2f km | Status: %s | Fare: %s]",
                id, rider.getName(), driverInfo, distance, status, fareInfo);
    }
}
