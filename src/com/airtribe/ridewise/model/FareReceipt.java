package com.airtribe.ridewise.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Domain Entity representing a Fare Receipt generated upon ride completion.
 * Demonstrates Composition relationship with Ride.
 */
public class FareReceipt {
    private final String receiptId;
    private final String rideId;
    private final double amount;
    private final String fareStrategyName;
    private final LocalDateTime generatedAt;

    public FareReceipt(String receiptId, String rideId, double amount, String fareStrategyName) {
        this.receiptId = Objects.requireNonNull(receiptId, "Receipt ID cannot be null");
        this.rideId = Objects.requireNonNull(rideId, "Ride ID cannot be null");
        this.amount = amount;
        this.fareStrategyName = fareStrategyName != null ? fareStrategyName : "Standard";
        this.generatedAt = LocalDateTime.now();
    }

    public String getReceiptId() {
        return receiptId;
    }

    public String getRideId() {
        return rideId;
    }

    public double getAmount() {
        return amount;
    }

    public String getFareStrategyName() {
        return fareStrategyName;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("FareReceipt [Receipt ID: %s | Ride ID: %s | Amount: ₹%.2f | Strategy: %s | Issued At: %s]",
                receiptId, rideId, amount, fareStrategyName, generatedAt.format(formatter));
    }
}
