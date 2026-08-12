package com.airtribe.ridewise.service;

import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.util.IdGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service managing Rider registration and queries.
 * Adheres to Single Responsibility Principle (SRP).
 */
public class RiderService {
    private final Map<String, Rider> riderRepository = new ConcurrentHashMap<>();

    /**
     * Registers a new rider in the system.
     */
    public Rider registerRider(String name, Location location) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Rider name cannot be empty");
        }
        if (location == null) {
            throw new IllegalArgumentException("Location cannot be null");
        }
        String id = IdGenerator.generateRiderId();
        Rider rider = new Rider(id, name.trim(), location);
        riderRepository.put(id, rider);
        return rider;
    }

    /**
     * Retrieves a rider by their unique ID.
     */
    public Optional<Rider> getRiderById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(riderRepository.get(id));
    }

    /**
     * Lists all registered riders.
     */
    public List<Rider> getAllRiders() {
        return Collections.unmodifiableList(new ArrayList<>(riderRepository.values()));
    }
}
