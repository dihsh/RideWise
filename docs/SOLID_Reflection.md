# SOLID Principles & Design Reflection - RideWise

This document details how **SOLID principles**, **Object-Oriented Design patterns**, and **Clean Code guidelines** are explicitly implemented in the **RideWise** architecture.

---

## 1. Single Responsibility Principle (SRP)
> *"A class should have one, and only one, reason to change."*

- **`RiderService`**: Manages rider lifecycle, registration, and lookups exclusively.
- **`DriverService`**: Manages driver registration, availability toggling, location updates, and driver queries.
- **`RideService`**: Handles ride orchestration, lifecycle transitions (`REQUESTED` -> `ASSIGNED` -> `COMPLETED`), and driver-ride associations. It delegates driver matching and fare calculations to dedicated strategies.
- **`FareCalculator` / Strategies**: Separate pricing rules into dedicated strategy classes (`DefaultFareStrategy`, `PeakHourFareStrategy`), isolating financial business logic from ride lifecycle management.

---

## 2. Open-Closed Principle (OCP)
> *"Software entities should be open for extension, but closed for modification."*

- **Ride Matching Strategies**: New driver allocation algorithms (e.g., `HighestRatedDriverStrategy` or `ZoneBasedMatchingStrategy`) can be introduced by creating a class implementing `RideMatchingStrategy`. Core allocation logic in `RideService` remains completely untouched.
- **Fare Strategies**: Introducing corporate discount pricing or promotional coupon pricing requires adding a new implementation of `FareStrategy` without altering `RideService` or `Ride` domain models.

---

## 3. Liskov Substitution Principle (LSP)
> *"Subtypes must be substitutable for their base types."*

- All strategy implementations (`NearestDriverStrategy`, `LeastActiveDriverStrategy`) conform to the contract defined by `RideMatchingStrategy`.
- `RideService` can accept *any* `RideMatchingStrategy` or `FareStrategy` implementation at runtime without unexpected side-effects or contract violations.

---

## 4. Interface Segregation Principle (ISP)
> *"Clients should not be forced to depend upon interfaces that they do not use."*

- Instead of creating a bloated `RideManagerStrategy` interface containing matching, pricing, rating, and route evaluation methods, RideWise splits functionality into small, single-purpose interfaces:
  - `RideMatchingStrategy`: Focused solely on driver allocation.
  - `FareStrategy`: Focused solely on calculating fare amounts.

---

## 5. Dependency Inversion Principle (DIP)
> *"High-level modules should not depend on low-level modules. Both should depend on abstractions."*

- `RideService` (high-level module) depends directly on `RideMatchingStrategy` and `FareStrategy` (interfaces), not concrete implementations like `NearestDriverStrategy` or `DefaultFareStrategy`.
- Concrete strategies are injected into `RideService` via constructor injection or method-level parameter override.

---

## 6. Law of Demeter (Principle of Least Knowledge)
> *"Talk only to your immediate friends; don't talk to strangers."*

- `RideService` interacts directly with its collaborator services (`RiderService`, `DriverService`) and strategy objects.
- It avoids deep method chains (e.g., `ride.getDriver().getCurrentLocation().getCoordinateX()`). Distance computation logic is encapsulated within `Location.distanceTo(otherLocation)`.

---

## 7. Core Design Principles: DRY, KISS & YAGNI

- **DRY (Don't Repeat Yourself)**: Distance calculations are unified inside `Location.distanceTo(...)`. ID generation logic is centralized in `IdGenerator`.
- **KISS (Keep It Simple, Stupid)**: Clean domain models using standard Java collections (`Map`, `List`) and clear enum states without over-engineered persistence frameworks for an LLD console context.
- **YAGNI (You Aren't Gonna Need It)**: Built an agile LLD core focusing on requested functional requirements (Rider, Driver, Strategy, Lifecycle, Pricing, Console Menu) without speculative complexity.
