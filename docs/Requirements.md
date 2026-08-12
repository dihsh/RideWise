# RideWise Requirements Specification

## 1. Functional Requirements

### Rider Management
- **Rider Registration**: Register riders with unique IDs (e.g., `RDR-101`), full name, and 2D spatial coordinates `(x, y)`.
- **Rider Lookup**: Retrieve rider details by ID or view all registered riders.

### Driver Management
- **Driver Registration**: Register drivers with unique IDs (e.g., `DRV-201`), full name, initial location coordinates `(x, y)`, vehicle type (`BIKE`, `AUTO`, `CAR`), and default availability set to `true`.
- **Availability Tracking**: Update driver status when assigned to or released from a ride.
- **Location Updates**: Update driver position dynamically.
- **Available Driver Query**: Filter and list only drivers currently available for assignment.

### Ride Request & Lifecycle Management
- **Request Ride**: A rider can request a ride specifying trip distance.
- **Driver Allocation Strategy**: Dynamically match an available driver using interchangeable strategy implementations:
  - `NearestDriverStrategy`: Selects driver physically closest to rider's coordinates.
  - `LeastActiveDriverStrategy`: Selects driver with fewest completed trips to balance workload (tie-broken by distance).
- **Status Lifecycle Tracking**: Track ride state progression:
  - `REQUESTED` -> `ASSIGNED` -> `COMPLETED` / `CANCELLED`.
- **Fare Calculation & Billing**: Calculate final fare dynamically when completing a ride using interchangeable strategy implementations:
  - `DefaultFareStrategy`: Base Fee (₹30) + (Distance * Vehicle Type Per-Km Rate).
  - `PeakHourFareStrategy`: Applies dynamic surge multiplier (e.g., 1.5x) on default fare.
- **Fare Receipt Generation**: Produce detailed `FareReceipt` with unique receipt ID, amount, strategy used, and timestamp.

---

## 2. Non-Functional Requirements

- **Maintainability & Clean Architecture**: Modular separation across Model, Service, Strategy, Exception, and Utility layers.
- **Extensibility**: Adding new pricing policies (e.g., flat discount, subscription rate) or allocation strategies (e.g., highest rated driver) requires adding new strategy classes without modifying core logic (Open-Closed Principle).
- **Low Coupling & High Cohesion**: Services communicate via strategy abstractions (`RideMatchingStrategy`, `FareStrategy`) rather than concrete classes (Dependency Inversion Principle).
- **Robus Error Handling**: Graceful exception handling for unassigned rides (`NoDriverAvailableException`), invalid input formats (`InvalidInputException`), and non-existent IDs (`RideNotFoundException`).
- **Standard Compliance**: Written in pure Java 21 standard library without external framework dependencies.
