# RideWise 🚗⚡

**RideWise** is a modular, console-based Ride-Sharing (Uber/Ola style) System built in **Java** showcasing Low-Level Design (LLD), Object-Oriented Programming (OOP) design patterns, and SOLID principles.

---

## 🌟 Key Features

- **Rider & Driver Management**: Register riders and drivers with 2D spatial coordinates and vehicle types (`BIKE`, `AUTO`, `CAR`).
- **Dynamic Allocation Strategies (Strategy Pattern)**:
  - `NearestDriverStrategy`: Matches the driver closest to the rider.
  - `LeastActiveDriverStrategy`: Balances driver workload by matching drivers with fewest completed trips.
- **Dynamic Fare Pricing Strategies**:
  - `DefaultFareStrategy`: Base booking fee + distance * vehicle rate per km.
  - `PeakHourFareStrategy`: Dynamic 1.5x surge pricing.
- **Ride Lifecycle Tracking**: Manage status transitions (`REQUESTED` -> `ASSIGNED` -> `COMPLETED` / `CANCELLED`).
- **Composition & Receipts**: Automatic generation of `FareReceipt` objects upon ride completion.

---

## 📐 Design & SOLID Highlights

- **SRP**: Dedicated services (`RiderService`, `DriverService`, `RideService`) and strategy classes.
- **OCP & DIP**: Core services depend on `RideMatchingStrategy` and `FareStrategy` abstractions, allowing easy strategy extensions without modifying core code.
- **ISP**: Small, focused interfaces for matching and pricing.
- **Law of Demeter**: Clean collaborator interactions and direct parameter delegation.

---

## 📁 Project Structure

```text
src/com/airtribe/ridewise/
├── Main.java
├── model/ (Rider, Driver, Ride, FareReceipt, Location, RideStatus, VehicleType)
├── strategy/ (RideMatchingStrategy, NearestDriverStrategy, LeastActiveDriverStrategy, FareStrategy, DefaultFareStrategy, PeakHourFareStrategy)
├── service/ (RiderService, DriverService, RideService)
├── exception/ (NoDriverAvailableException, RideNotFoundException, InvalidInputException)
└── util/ (IdGenerator)
docs/ (Requirements.md, Class_Model.md, SOLID_Reflection.md, Object_Relationships.md)
```

---

## 🚀 Quick Start (Compile & Run)

### Compile
```bash
javac -d bin -sourcepath src src/com/airtribe/ridewise/Main.java
```

### Run
```bash
java -cp bin com.airtribe.ridewise.Main
```
