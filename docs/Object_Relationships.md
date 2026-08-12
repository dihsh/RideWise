# Object Relationships in RideWise

This document outlines the fundamental object relationships implemented in **RideWise**.

---

## Relationship Summary Matrix

| Source Entity | Target Entity | Relationship Type | Ownership / Lifecycle |
|---|---|---|---|
| `Rider` | `Ride` | **Association** | Independent lifecycles. Rider requests rides over time. |
| `Driver` | `Ride` | **Association** | Independent lifecycles. Driver gets assigned/released dynamically. |
| `Ride` | `FareReceipt` | **Composition** | `FareReceipt` is created by and belongs exclusively to a single `Ride`. If a ride record is purged, its receipt is destroyed. |
| `RideService` | `RideMatchingStrategy` | **Aggregation / Strategy Composition** | Strategy is injected into `RideService`. Strategies exist independently and can be swapped dynamically. |
| `RideService` | `FareStrategy` | **Aggregation / Strategy Composition** | Strategy is injected into `RideService`. Pricing strategies can be changed per completion request. |
| `Ride` | `Location` | **Value Object Composition** | Immutable `Location` objects define coordinates for Riders and Drivers. |

---

## Detailed Structural Breakdown

### 1. Rider → Ride (Association)
- A `Rider` exists independently of any individual `Ride`.
- A `Ride` holds a reference to the `Rider` who initiated the booking (`Ride.getRider()`).

### 2. Driver → Ride (Association)
- A `Driver` can be assigned to a `Ride` when available (`Ride.setDriver(driver)`).
- When the ride is `COMPLETED` or `CANCELLED`, the driver is freed (`driver.setAvailable(true)`).

### 3. Ride → FareReceipt (Composition)
- A `FareReceipt` is generated when a ride reaches the `COMPLETED` status.
- The receipt holds references to the ride ID, final amount, strategy name, and timestamp. It has no independent existence outside the ride context.

### 4. RideService → Strategies (Composition via Dependency Injection)
- `RideService` uses composition over inheritance. Rather than inheriting from a base `MatchingRideService` or `PeakFareRideService`, it delegates algorithmic behavior to strategy interfaces passed via constructors or method parameters.
