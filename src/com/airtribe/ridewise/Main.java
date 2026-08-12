package com.airtribe.ridewise;

import com.airtribe.ridewise.exception.NoDriverAvailableException;
import com.airtribe.ridewise.exception.RideNotFoundException;
import com.airtribe.ridewise.model.Driver;
import com.airtribe.ridewise.model.FareReceipt;
import com.airtribe.ridewise.model.Location;
import com.airtribe.ridewise.model.Ride;
import com.airtribe.ridewise.model.Rider;
import com.airtribe.ridewise.model.VehicleType;
import com.airtribe.ridewise.service.DriverService;
import com.airtribe.ridewise.service.RideService;
import com.airtribe.ridewise.service.RiderService;
import com.airtribe.ridewise.strategy.DefaultFareStrategy;
import com.airtribe.ridewise.strategy.FareStrategy;
import com.airtribe.ridewise.strategy.LeastActiveDriverStrategy;
import com.airtribe.ridewise.strategy.NearestDriverStrategy;
import com.airtribe.ridewise.strategy.PeakHourFareStrategy;
import com.airtribe.ridewise.strategy.RideMatchingStrategy;

import java.util.List;
import java.util.Scanner;

/**
 * RideWise Console Application Entry Point.
 * Provides an interactive menu using service layer operations with robust error handling.
 */
public class Main {
    private final RiderService riderService;
    private final DriverService driverService;
    private final RideService rideService;
    private final Scanner scanner;

    public Main() {
        this.riderService = new RiderService();
        this.driverService = new DriverService();
        this.rideService = new RideService(riderService, driverService);
        this.scanner = new Scanner(System.in);
        seedSampleData();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    private void seedSampleData() {
        // Seed initial riders and drivers for seamless evaluation
        Rider r1 = riderService.registerRider("Alice Vance", new Location(2.0, 3.0));
        Rider r2 = riderService.registerRider("Bob Smith", new Location(10.0, 15.0));

        Driver d1 = driverService.registerDriver("Charlie Cab", new Location(2.5, 3.5), VehicleType.CAR);
        Driver d2 = driverService.registerDriver("David Bike", new Location(1.0, 1.0), VehicleType.BIKE);
        Driver d3 = driverService.registerDriver("Eva Auto", new Location(12.0, 14.0), VehicleType.AUTO);
    }

    public void run() {
        System.out.println("==================================================");
        System.out.println("       WELCOME TO RIDEWISE CAB ALLOCATION        ");
        System.out.println("==================================================");

        boolean running = true;
        while (running) {
            printMenu();
            try {
                System.out.print("Select an option (1-7): ");
                String input = scanner.nextLine().trim();
                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1 -> handleAddRider();
                    case 2 -> handleAddDriver();
                    case 3 -> handleViewAvailableDrivers();
                    case 4 -> handleRequestRide();
                    case 5 -> handleCompleteRide();
                    case 6 -> handleViewRides();
                    case 7 -> {
                        System.out.println("\nThank you for using RideWise. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("❌ Invalid option. Please enter a number between 1 and 7.");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Input error: Please enter a valid integer choice.");
            } catch (Exception e) {
                System.out.println("❌ Unexpected error: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println("1. Add Rider");
        System.out.println("2. Add Driver");
        System.out.println("3. View Available Drivers");
        System.out.println("4. Request Ride");
        System.out.println("5. Complete Ride");
        System.out.println("6. View Rides");
        System.out.println("7. Exit");
        System.out.println("-------------------------------------------");
    }

    private void handleAddRider() {
        System.out.println("\n--- Add New Rider ---");
        System.out.print("Enter Rider Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("❌ Name cannot be empty.");
            return;
        }

        double x = readDoubleInput("Enter Rider Location X coordinate: ");
        double y = readDoubleInput("Enter Rider Location Y coordinate: ");

        Rider rider = riderService.registerRider(name, new Location(x, y));
        System.out.printf("✅ Rider registered successfully! ID: %s | Name: %s | Location: %s%n",
                rider.getId(), rider.getName(), rider.getLocation());
    }

    private void handleAddDriver() {
        System.out.println("\n--- Add New Driver ---");
        System.out.print("Enter Driver Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("❌ Name cannot be empty.");
            return;
        }

        double x = readDoubleInput("Enter Driver Location X coordinate: ");
        double y = readDoubleInput("Enter Driver Location Y coordinate: ");

        System.out.println("Select Vehicle Type:");
        System.out.println("1. BIKE (Base Rate ₹10/km)");
        System.out.println("2. AUTO (Base Rate ₹15/km)");
        System.out.println("3. CAR  (Base Rate ₹25/km)");
        int vChoice = readIntInput("Choice (1-3): ");

        VehicleType vehicleType = switch (vChoice) {
            case 1 -> VehicleType.BIKE;
            case 2 -> VehicleType.AUTO;
            default -> VehicleType.CAR;
        };

        Driver driver = driverService.registerDriver(name, new Location(x, y), vehicleType);
        System.out.printf("✅ Driver registered successfully! ID: %s | Name: %s | Vehicle: %s | Location: %s%n",
                driver.getId(), driver.getName(), driver.getVehicleType(), driver.getCurrentLocation());
    }

    private void handleViewAvailableDrivers() {
        System.out.println("\n--- Available Drivers ---");
        List<Driver> drivers = driverService.getAvailableDrivers();
        if (drivers.isEmpty()) {
            System.out.println("⚠️  No drivers currently available.");
            return;
        }
        for (Driver d : drivers) {
            System.out.printf("• [%s] %s | Vehicle: %s | Location: %s | Rides Completed: %d%n",
                    d.getId(), d.getName(), d.getVehicleType(), d.getCurrentLocation(), d.getTotalRidesCompleted());
        }
    }

    private void handleRequestRide() {
        System.out.println("\n--- Request a Ride ---");
        List<Rider> riders = riderService.getAllRiders();
        if (riders.isEmpty()) {
            System.out.println("⚠️  No riders registered. Please add a rider first.");
            return;
        }

        System.out.println("Registered Riders:");
        for (Rider r : riders) {
            System.out.printf("  ID: %-8s | Name: %-15s | Location: %s%n", r.getId(), r.getName(), r.getLocation());
        }

        System.out.print("Enter Rider ID: ");
        String riderId = scanner.nextLine().trim().toUpperCase();

        double distance = readDoubleInput("Enter trip distance in KM: ");
        if (distance <= 0) {
            System.out.println("❌ Distance must be greater than 0.");
            return;
        }

        System.out.println("Select Ride Allocation Strategy:");
        System.out.println("1. Nearest Driver Strategy (Distance based)");
        System.out.println("2. Least Active Driver Strategy (Workload balancing)");
        int sChoice = readIntInput("Choice (1-2): ");

        RideMatchingStrategy strategy = (sChoice == 2)
                ? new LeastActiveDriverStrategy()
                : new NearestDriverStrategy();

        try {
            Ride ride = rideService.requestRide(riderId, distance, strategy);
            System.out.println("\n🎉 RIDE ASSIGNED SUCCESSFULLY!");
            System.out.println("----------------------------------------");
            System.out.println("Ride ID       : " + ride.getId());
            System.out.println("Rider         : " + ride.getRider().getName());
            System.out.println("Assigned Driver: " + ride.getDriver().getName() + " (" + ride.getDriver().getVehicleType() + ")");
            System.out.println("Distance      : " + ride.getDistance() + " km");
            System.out.println("Status        : " + ride.getStatus());
            System.out.println("----------------------------------------");
        } catch (NoDriverAvailableException e) {
            System.out.println("⚠️ Allocation Failed: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Error requesting ride: " + e.getMessage());
        }
    }

    private void handleCompleteRide() {
        System.out.println("\n--- Complete a Ride ---");
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            System.out.println("⚠️  No rides present in the system.");
            return;
        }

        System.out.println("Active Rides:");
        for (Ride r : rides) {
            System.out.printf("  ID: %-10s | Rider: %-12s | Status: %s%n", r.getId(), r.getRider().getName(), r.getStatus());
        }

        System.out.print("Enter Ride ID to complete: ");
        String rideId = scanner.nextLine().trim().toUpperCase();

        System.out.println("Select Pricing Strategy:");
        System.out.println("1. Standard Default Pricing (Base Fee + Distance * Rate)");
        System.out.println("2. Peak Hour Surge Pricing (1.5x Dynamic Multiplier)");
        int pChoice = readIntInput("Choice (1-2): ");

        FareStrategy fareStrategy = (pChoice == 2)
                ? new PeakHourFareStrategy(1.5)
                : new DefaultFareStrategy();

        try {
            FareReceipt receipt = rideService.completeRide(rideId, fareStrategy);
            System.out.println("\n🧾 RIDE COMPLETED & RECEIPT GENERATED!");
            System.out.println("----------------------------------------");
            System.out.println(receipt);
            System.out.println("----------------------------------------");
        } catch (RideNotFoundException e) {
            System.out.println("❌ " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Failed to complete ride: " + e.getMessage());
        }
    }

    private void handleViewRides() {
        System.out.println("\n--- Ride History & Status ---");
        List<Ride> rides = rideService.getAllRides();
        if (rides.isEmpty()) {
            System.out.println("⚠️  No rides requested yet.");
            return;
        }

        for (Ride r : rides) {
            System.out.println(r);
        }
    }

    private double readDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine().trim();
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid decimal number. Please try again.");
            }
        }
    }

    private int readIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String line = scanner.nextLine().trim();
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid integer choice. Please try again.");
            }
        }
    }
}
