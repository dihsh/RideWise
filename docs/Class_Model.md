# RideWise Class Model & Architecture

## System Architecture Overview

RideWise follows a clean multi-layered architecture separating Domain Entities, Strategy Interfaces/Implementations, Service Management, and Console User Interface.

```mermaid
classDiagram
    class Location {
        -double x
        -double y
        +distanceTo(Location other) double
    }

    class Rider {
        -String id
        -String name
        -Location location
    }

    class Driver {
        -String id
        -String name
        -Location currentLocation
        -boolean available
        -VehicleType vehicleType
        -int totalRidesCompleted
    }

    class Ride {
        -String id
        -Rider rider
        -Driver driver
        -double distance
        -RideStatus status
        -FareReceipt fareReceipt
    }

    class FareReceipt {
        -String receiptId
        -String rideId
        -double amount
        -String fareStrategyName
        -LocalDateTime generatedAt
    }

    class RideMatchingStrategy {
        <<interface>>
        +findDriver(Rider rider, List~Driver~ drivers) Driver
    }

    class NearestDriverStrategy {
        +findDriver(Rider rider, List~Driver~ drivers) Driver
    }

    class LeastActiveDriverStrategy {
        +findDriver(Rider rider, List~Driver~ drivers) Driver
    }

    class FareStrategy {
        <<interface>>
        +calculateFare(Ride ride) double
        +getStrategyName() String
    }

    class DefaultFareStrategy {
        +calculateFare(Ride ride) double
    }

    class PeakHourFareStrategy {
        +calculateFare(Ride ride) double
    }

    class RideService {
        -RiderService riderService
        -DriverService driverService
        -RideMatchingStrategy defaultMatchingStrategy
        -FareStrategy defaultFareStrategy
        +requestRide(String riderId, double distance, RideMatchingStrategy strategy) Ride
        +completeRide(String rideId, FareStrategy strategy) FareReceipt
    }

    RideMatchingStrategy <|.. NearestDriverStrategy
    RideMatchingStrategy <|.. LeastActiveDriverStrategy
    FareStrategy <|.. DefaultFareStrategy
    FareStrategy <|.. PeakHourFareStrategy

    Rider "1" -- "1" Location
    Driver "1" -- "1" Location
    Ride "1" -- "1" Rider
    Ride "0..1" -- "1" Driver
    Ride "1" *-- "0..1" FareReceipt
    RideService --> RideMatchingStrategy
    RideService --> FareStrategy
```

---

## Key Domain Components

| Component | Layer | Description |
|---|---|---|
| `Rider` | Model | Represents a passenger requesting rides. |
| `Driver` | Model | Represents a vehicle operator with location, vehicle type, availability, and trip count. |
| `Ride` | Model | Core aggregate maintaining trip state, assigned driver, distance, and billing status. |
| `FareReceipt` | Model | Immutable billing summary produced upon ride completion. |
| `RideMatchingStrategy` | Strategy | Interface for driver allocation logic. |
| `FareStrategy` | Strategy | Interface for pricing algorithms. |
| `RideService` | Service | Orchestrates allocation, trip status transitions, and receipt generation. |
