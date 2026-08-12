package com.airtribe.ridewise.model;

import java.util.Objects;

/**
 * Domain Entity representing a Rider in the system.
 */
public class Rider {
    private final String id;
    private String name;
    private Location location;

    public Rider(String id, String name, Location location) {
        this.id = Objects.requireNonNull(id, "Rider ID cannot be null");
        this.name = Objects.requireNonNull(name, "Rider name cannot be null");
        this.location = Objects.requireNonNull(location, "Rider location cannot be null");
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

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Rider rider = (Rider) o;
        return Objects.equals(id, rider.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Rider{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", location=" + location +
                '}';
    }
}
