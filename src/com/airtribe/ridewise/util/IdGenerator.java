package com.airtribe.ridewise.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe ID Generator for RideWise domain entities.
 */
public class IdGenerator {
    private static final AtomicInteger riderCounter = new AtomicInteger(100);
    private static final AtomicInteger driverCounter = new AtomicInteger(200);
    private static final AtomicInteger rideCounter = new AtomicInteger(300);
    private static final AtomicInteger receiptCounter = new AtomicInteger(400);

    public static String generateRiderId() {
        return "RDR-" + riderCounter.incrementAndGet();
    }

    public static String generateDriverId() {
        return "DRV-" + driverCounter.incrementAndGet();
    }

    public static String generateRideId() {
        return "RIDE-" + rideCounter.incrementAndGet();
    }

    public static String generateReceiptId() {
        return "RCPT-" + receiptCounter.incrementAndGet();
    }
}
