package com.smartparking;

import com.smartparking.exception.ParkingFullException;
import com.smartparking.model.Bike;
import com.smartparking.model.Car;
import com.smartparking.model.ParkingRecord;
import com.smartparking.model.Truck;
import com.smartparking.model.Vehicle;
import com.smartparking.service.ParkingService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ParkingService parkingService = new ParkingService();
        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================================");
        System.out.println("    SMART PARKING LOT MANAGEMENT SYSTEM           ");
        System.out.println("==================================================");

        // Attempt seeding initial slots if DB is ready
        try {
            parkingService.seedSlots();
        } catch (Exception e) {
            System.out.println("[Notice] Could not auto-connect or seed database on startup: " + e.getMessage());
            System.out.println("Make sure PostgreSQL is running and schema.sql is executed.\n");
        }

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Park Vehicle (Bike / Car / Truck)");
            System.out.println("2. Exit Vehicle & Calculate Fee");
            System.out.println("3. View Parking Slot Statuses");
            System.out.println("4. Seed Default Slots to DB");
            System.out.println("5. Exit System");
            System.out.print("Select an option (1-5): ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    parkVehicleFlow(parkingService, scanner);
                    break;
                case "2":
                    exitVehicleFlow(parkingService, scanner);
                    break;
                case "3":
                    viewSlotsFlow(parkingService);
                    break;
                case "4":
                    seedSlotsFlow(parkingService);
                    break;
                case "5":
                    System.out.println("Exiting Smart Parking Lot System. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option. Please choose between 1 and 5.");
            }
        }
    }

    private static void parkVehicleFlow(ParkingService service, Scanner scanner) {
        System.out.println("\n--- PARK VEHICLE ---");
        System.out.println("Select Vehicle Type:");
        System.out.println("1. Bike");
        System.out.println("2. Car");
        System.out.println("3. Truck");
        System.out.print("Choice: ");
        String typeChoice = scanner.nextLine().trim();

        System.out.print("Enter Vehicle Number (e.g. MH-12-AB-1234): ");
        String vehicleNumber = scanner.nextLine().trim().toUpperCase();

        if (vehicleNumber.isEmpty()) {
            System.out.println("Vehicle number cannot be empty.");
            return;
        }

        Vehicle vehicle;
        switch (typeChoice) {
            case "1":
                vehicle = new Bike(vehicleNumber);
                break;
            case "2":
                vehicle = new Car(vehicleNumber);
                break;
            case "3":
                vehicle = new Truck(vehicleNumber);
                break;
            default:
                System.out.println("Invalid vehicle type selected.");
                return;
        }

        System.out.print("Simulate entry time? (y/N) [Default = NOW]: ");
        String simChoice = scanner.nextLine().trim();
        if (simChoice.equalsIgnoreCase("y")) {
            System.out.print("Enter hours spent in past (e.g. 2 for 2 hours ago): ");
            try {
                long hoursAgo = Long.parseLong(scanner.nextLine().trim());
                vehicle.setEntryTime(LocalDateTime.now().minusHours(hoursAgo));
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Using current time as entry time.");
            }
        }

        try {
            String assignedSlot = service.parkVehicle(vehicle);
            System.out.println("\n[SUCCESS] " + vehicle.getType() + " [" + vehicleNumber +
                    "] parked successfully in Slot: " + assignedSlot);
            System.out.println("Entry Time: " + vehicle.getEntryTime());
        } catch (ParkingFullException e) {
            System.err.println("\n[PARKING FULL] " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("\n[ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\n[DATABASE ERROR] Failed to park vehicle: " + e.getMessage());
        }
    }

    private static void exitVehicleFlow(ParkingService service, Scanner scanner) {
        System.out.println("\n--- EXIT VEHICLE & CALCULATE FEE ---");
        System.out.print("Enter Vehicle Number: ");
        String vehicleNumber = scanner.nextLine().trim().toUpperCase();

        if (vehicleNumber.isEmpty()) {
            System.out.println("Vehicle number cannot be empty.");
            return;
        }

        try {
            ParkingRecord record = service.unparkVehicle(vehicleNumber);
            System.out.println("\n==============================================");
            System.out.println("             PARKING RECEIPT                  ");
            System.out.println("==============================================");
            System.out.println("Vehicle Number : " + record.getVehicleNumber());
            System.out.println("Vehicle Type   : " + record.getVehicleType());
            System.out.println("Slot Released  : " + record.getSlotNumber());
            System.out.println("Entry Time     : " + record.getEntryTime());
            System.out.println("Exit Time      : " + record.getExitTime());
            System.out.println("Total Fee      : Rs. " + String.format("%.2f", record.getFee()));
            System.out.println("==============================================");
        } catch (IllegalArgumentException e) {
            System.err.println("\n[ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\n[DATABASE ERROR] Failed to process vehicle exit: " + e.getMessage());
        }
    }

    private static void viewSlotsFlow(ParkingService service) {
        System.out.println("\n--- PARKING SLOT STATUSES ---");
        try {
            List<String> slots = service.getSlotStatuses();
            if (slots.isEmpty()) {
                System.out.println("No slots found in database. Please run seed option (Option 4).");
            } else {
                for (String slot : slots) {
                    System.out.println(slot);
                }
            }
        } catch (Exception e) {
            System.err.println("[DATABASE ERROR] Could not fetch slot statuses: " + e.getMessage());
        }
    }

    private static void seedSlotsFlow(ParkingService service) {
        System.out.println("\n--- SEEDING DEFAULT SLOTS ---");
        try {
            service.seedSlots();
            System.out.println("[SUCCESS] Initial parking slots seeded into database.");
        } catch (Exception e) {
            System.err.println("[DATABASE ERROR] Failed to seed slots: " + e.getMessage());
        }
    }
}
