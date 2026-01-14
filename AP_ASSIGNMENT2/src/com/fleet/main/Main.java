package com.fleet.main;

import java.util.*;
import com.fleet.exceptions.InvalidOperationException;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.Vehicle;
import com.fleet.vehicles.land.*;
import com.fleet.vehicles.air.Airplane;
import com.fleet.vehicles.water.CargoShip;
import com.fleet.fleet.FleetManager;
import com.fleet.utils.VehicleComparators;

public class Main {
    private static FleetManager fleetManager = new FleetManager();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        displayWelcomeBanner();
        initializeDemoFleet();
        startCommandLineInterface();
    }

    private static void displayWelcomeBanner() {
        System.out.println("\nTRANSPORTATION FLEET MANAGEMENT SYSTEM");
        System.out.println("Assignment 2 - Collections & File I/O Enhanced\n");
    }

    private static void initializeDemoFleet() {
        try {
            Vehicle[] sampleVehicles = {
                    new Car("CAR001", "Toyota Camry"),
                    new Car("CAR002", "Honda Accord"),
                    new Truck("TRUCK001", "Ford F-150"),
                    new Truck("TRUCK002", "Chevrolet Silverado"),
                    new Bus("BUS001", "Mercedes Sprinter"),
                    new Bus("BUS002", "Volvo 9700"),
                    new Airplane("PLANE001", "Boeing 737"),
                    new Airplane("PLANE002", "Airbus A320"),
                    new CargoShip("SHIP001", "Atlantic Cargo"),
                    new CargoShip("SHIP002", "Pacific Freight")
            };
            for (Vehicle v : sampleVehicles) {
                fleetManager.addVehicle(v);
            }
            ((FuelConsumable) sampleVehicles[0]).refuel(50);
            ((FuelConsumable) sampleVehicles[1]).refuel(45);
            ((FuelConsumable) sampleVehicles[2]).refuel(80);
            ((FuelConsumable) sampleVehicles[3]).refuel(75);
            ((FuelConsumable) sampleVehicles[4]).refuel(100);
            ((FuelConsumable) sampleVehicles[5]).refuel(95);
            ((FuelConsumable) sampleVehicles[6]).refuel(1000);
            ((FuelConsumable) sampleVehicles[7]).refuel(950);
            ((PassengerCarrier) sampleVehicles[0]).boardPassengers(2);
            ((PassengerCarrier) sampleVehicles[1]).boardPassengers(3);
            ((CargoCarrier) sampleVehicles[2]).loadCargo(3000);
            ((CargoCarrier) sampleVehicles[3]).loadCargo(2500);
            ((PassengerCarrier) sampleVehicles[4]).boardPassengers(25);
            ((CargoCarrier) sampleVehicles[4]).loadCargo(200);
            ((PassengerCarrier) sampleVehicles[5]).boardPassengers(30);
            ((CargoCarrier) sampleVehicles[5]).loadCargo(250);
            ((PassengerCarrier) sampleVehicles[6]).boardPassengers(180);
            ((CargoCarrier) sampleVehicles[6]).loadCargo(8000);
            ((PassengerCarrier) sampleVehicles[7]).boardPassengers(165);
            ((CargoCarrier) sampleVehicles[7]).loadCargo(7500);
            ((CargoCarrier) sampleVehicles[8]).loadCargo(30000);
            ((CargoCarrier) sampleVehicles[9]).loadCargo(28000);
            System.out.println("Demo fleet created successfully with " + fleetManager.getFleetSize() + " vehicles.\n");
        } catch (Exception e) {
            System.out.println("Error creating demo fleet: " + e.getMessage());
        }
    }

    private static void startCommandLineInterface() {
        boolean running = true;
        while (running) {
            displayMainMenu();
            int userChoice = readIntegerInput("Enter your choice (1-22): ");
            System.out.println();
            try {
                switch (userChoice) {
                    case 1 -> handleAddVehicle();
                    case 2 -> handleRemoveVehicle();
                    case 3 -> handleStartJourney();
                    case 4 -> handleRefuelFleet();
                    case 5 -> handlePerformMaintenance();
                    case 6 -> handleBoardPassengers();
                    case 7 -> handleDisembarkPassengers();
                    case 8 -> handleLoadCargo();
                    case 9 -> handleUnloadCargo();
                    case 10 -> handleGenerateReport();
                    case 11 -> handleSaveFleet();
                    case 12 -> handleLoadFleet();
                    case 13 -> handleSearchVehicles();
                    case 14 -> handleListMaintenance();
                    case 15 -> handleSortFleet();
                    case 16 -> handleDisplayDistinctModels();
                    case 17 -> handleDisplayDistinctTypes();
                    case 18 -> handleDisplayStatistics();
                    case 19 -> handleDisplayAnalysis();
                    case 20 -> handleFindExtremeVehicles();
                    case 21 -> handleDisplayFleetSummary();
                    case 22 -> {
                        performExit();
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            if (userChoice != 22) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\nMAIN MENU");
        System.out.println("\nBASIC OPERATIONS");
        System.out.println(" 1. Add Vehicle");
        System.out.println(" 2. Remove Vehicle");
        System.out.println(" 3. Start Journey");
        System.out.println(" 4. Refuel All Vehicles");
        System.out.println(" 5. Perform Fleet Maintenance");
        System.out.println("\nPASSENGER & CARGO OPERATIONS");
        System.out.println(" 6. Board Passengers");
        System.out.println(" 7. Disembark Passengers");
        System.out.println(" 8. Load Cargo");
        System.out.println(" 9. Unload Cargo");
        System.out.println("\nREPORTING & FILE OPERATIONS");
        System.out.println("10. Generate Fleet Report");
        System.out.println("11. Save Fleet to File");
        System.out.println("12. Load Fleet from File");
        System.out.println("\nSEARCH & FILTER");
        System.out.println("13. Search Vehicles");
        System.out.println("14. List Maintenance Needs");
        System.out.println("\nCOLLECTIONS & ANALYSIS");
        System.out.println("15. Sort Fleet (Multiple Criteria)");
        System.out.println("16. Display Distinct Models");
        System.out.println("17. Display Distinct Vehicle Types");
        System.out.println("18. Display Fleet Statistics");
        System.out.println("19. Generate Analysis Report");
        System.out.println("20. Find Extreme Vehicles");
        System.out.println("\nOTHER");
        System.out.println("21. Display All Vehicles");
        System.out.println("22. Exit\n");
    }

    private static void handleAddVehicle() {
        System.out.println("ADD VEHICLE");
        System.out.println("1. Car 2. Truck 3. Bus 4. Airplane 5. Cargo Ship");
        int vehicleType = readIntegerInput("Enter type (1-5): ");
        if (vehicleType < 1 || vehicleType > 5) {
            System.out.println("Invalid type.");
            return;
        }
        String vehicleId = readStringInput("Enter vehicle ID: ");
        String vehicleModel = readStringInput("Enter vehicle model: ");
        try {
            Vehicle newVehicle = switch (vehicleType) {
                case 1 -> new Car(vehicleId, vehicleModel);
                case 2 -> new Truck(vehicleId, vehicleModel);
                case 3 -> new Bus(vehicleId, vehicleModel);
                case 4 -> new Airplane(vehicleId, vehicleModel);
                case 5 -> new CargoShip(vehicleId, vehicleModel);
                default -> null;
            };
            fleetManager.addVehicle(newVehicle);
            if (newVehicle instanceof FuelConsumable fuelVehicle) {
                if (confirmAction("Add initial fuel?")) {
                    double fuelAmount = readDoubleInput("Enter fuel amount (L): ");
                    fuelVehicle.refuel(fuelAmount);
                    System.out.println("Fuel added successfully.");
                }
            }
            System.out.println("Vehicle added successfully.");
        } catch (InvalidOperationException e) {
            System.out.println("Failed to add vehicle: " + e.getMessage());
        }
    }

    private static void handleRemoveVehicle() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("REMOVE VEHICLE");
        fleetManager.displayFleetSummary();
        String vehicleId = readStringInput("\nEnter vehicle ID to remove: ");
        try {
            fleetManager.removeVehicle(vehicleId);
            System.out.println("Vehicle removed successfully.");
        } catch (InvalidOperationException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleStartJourney() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("START JOURNEY");
        double journeyDistance = readDoubleInput("Enter journey distance (km): ");
        if (journeyDistance <= 0) {
            System.out.println("Invalid distance.");
            return;
        }
        System.out.printf("Distance: %.1f km%n", journeyDistance);
        System.out.printf("Vehicles: %d%n", fleetManager.getFleetSize());
        if (confirmAction("Start journey for all vehicles?")) {
            fleetManager.startAllJourneys(journeyDistance);
        }
    }

    private static void handleRefuelFleet() {
        System.out.println("REFUEL FLEET");
        var fuelConsumingVehicles = fleetManager.getFuelConsumingVehicles();
        if (fuelConsumingVehicles.isEmpty()) {
            System.out.println("No fuel-consuming vehicles.");
            return;
        }
        System.out.println("Fuel-consuming vehicles: " + fuelConsumingVehicles.size());
        double fuelAmount = readDoubleInput("Enter fuel amount per vehicle (L): ");
        if (fuelAmount > 0) {
            fleetManager.refuelAll(fuelAmount);
        }
    }

    private static void handlePerformMaintenance() {
        System.out.println("FLEET MAINTENANCE");
        var vehiclesNeedingMaintenance = fleetManager.getVehiclesNeedingMaintenance();
        if (vehiclesNeedingMaintenance.isEmpty()) {
            System.out.println("No vehicles need maintenance.");
            return;
        }
        System.out.println("Vehicles needing maintenance:");
        for (Vehicle v : vehiclesNeedingMaintenance) {
            System.out.printf("  - %s (%s): %.1f km%n",
                    v.getId(), v.getClass().getSimpleName(), v.getCurrentMileage());
        }
        if (confirmAction("\nPerform maintenance on all?")) {
            fleetManager.maintainAll();
        }
    }

    private static void handleBoardPassengers() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("BOARD PASSENGERS");
        var passengerCarriers = fleetManager.getPassengerCarriers();
        if (passengerCarriers.isEmpty()) {
            System.out.println("No passenger-carrying vehicles in fleet.");
            return;
        }
        System.out.println("\nAvailable passenger vehicles:");
        for (PassengerCarrier pc : passengerCarriers) {
            Vehicle v = (Vehicle) pc;
            System.out.printf("  %s (%s) - Passengers: %d/%d%n",
                    v.getId(), v.getClass().getSimpleName(),
                    pc.getCurrentPassengers(), pc.getPassengerCapacity());
        }
        String vehicleId = readStringInput("\nEnter vehicle ID: ");
        int passengerCount = readIntegerInput("Enter number of passengers to board: ");
        try {
            fleetManager.boardPassengersOnVehicle(vehicleId, passengerCount);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleDisembarkPassengers() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("DISEMBARK PASSENGERS");
        var passengerCarriers = fleetManager.getPassengerCarriers();
        if (passengerCarriers.isEmpty()) {
            System.out.println("No passenger-carrying vehicles in fleet.");
            return;
        }
        System.out.println("\nAvailable passenger vehicles:");
        for (PassengerCarrier pc : passengerCarriers) {
            Vehicle v = (Vehicle) pc;
            System.out.printf("  %s (%s) - Passengers: %d/%d%n",
                    v.getId(), v.getClass().getSimpleName(),
                    pc.getCurrentPassengers(), pc.getPassengerCapacity());
        }
        String vehicleId = readStringInput("\nEnter vehicle ID: ");
        int passengerCount = readIntegerInput("Enter number of passengers to disembark: ");
        try {
            fleetManager.disembarkPassengersFromVehicle(vehicleId, passengerCount);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleLoadCargo() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("LOAD CARGO");
        var cargoCarriers = fleetManager.getCargoCarriers();
        if (cargoCarriers.isEmpty()) {
            System.out.println("No cargo-carrying vehicles in fleet.");
            return;
        }
        System.out.println("\nAvailable cargo vehicles:");
        for (CargoCarrier cc : cargoCarriers) {
            Vehicle v = (Vehicle) cc;
            System.out.printf("  %s (%s) - Cargo: %.1f/%.1f kg%n",
                    v.getId(), v.getClass().getSimpleName(),
                    cc.getCurrentCargo(), cc.getCargoCapacity());
        }
        String vehicleId = readStringInput("\nEnter vehicle ID: ");
        double cargoWeight = readDoubleInput("Enter cargo weight to load (kg): ");
        try {
            fleetManager.loadCargoOnVehicle(vehicleId, cargoWeight);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleUnloadCargo() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("UNLOAD CARGO");
        var cargoCarriers = fleetManager.getCargoCarriers();
        if (cargoCarriers.isEmpty()) {
            System.out.println("No cargo-carrying vehicles in fleet.");
            return;
        }
        System.out.println("\nAvailable cargo vehicles:");
        for (CargoCarrier cc : cargoCarriers) {
            Vehicle v = (Vehicle) cc;
            System.out.printf("  %s (%s) - Cargo: %.1f/%.1f kg%n",
                    v.getId(), v.getClass().getSimpleName(),
                    cc.getCurrentCargo(), cc.getCargoCapacity());
        }
        String vehicleId = readStringInput("\nEnter vehicle ID: ");
        double cargoWeight = readDoubleInput("Enter cargo weight to unload (kg): ");
        try {
            fleetManager.unloadCargoFromVehicle(vehicleId, cargoWeight);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleGenerateReport() {
        System.out.println("FLEET REPORT");
        String report = fleetManager.generateReport();
        System.out.println("\n" + report);
        if (confirmAction("Save report to file?")) {
            String filename = readStringInput("Enter filename (without extension): ");
            try (var writer = new java.io.PrintWriter(new java.io.FileWriter(filename + "_report.txt"))) {
                writer.println(report);
                System.out.println("Report saved to " + filename + "_report.txt");
            } catch (Exception e) {
                System.out.println("Error saving report: " + e.getMessage());
            }
        }
    }

    private static void handleSaveFleet() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("SAVE FLEET");
        String filename = readStringInput("Enter filename (without extension): ");
        fleetManager.saveToFile(filename + ".csv");
    }

    private static void handleLoadFleet() {
        System.out.println("LOAD FLEET");
        if (!fleetManager.isEmpty()) {
            if (!confirmAction("Current fleet will be replaced. Continue?")) {
                return;
            }
        }
        String filename = readStringInput("Enter filename (without extension): ");
        fleetManager.loadFromFile(filename + ".csv");
    }

    private static void handleSearchVehicles() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("SEARCH VEHICLES");
        System.out.println("1. By vehicle type");
        System.out.println("2. By capability");
        System.out.println("3. By maintenance status");
        int searchType = readIntegerInput("Select search type (1-3): ");
        switch (searchType) {
            case 1 -> performSearchByType();
            case 2 -> performSearchByCapability();
            case 3 -> performSearchByMaintenance();
            default -> System.out.println("Invalid choice.");
        }
    }

    private static void performSearchByType() {
        System.out.println("\n1. Car 2. Truck 3. Bus 4. Airplane 5. Cargo Ship");
        int choice = readIntegerInput("Enter choice (1-5): ");
        Class<?> vehicleClass = switch (choice) {
            case 1 -> Car.class;
            case 2 -> Truck.class;
            case 3 -> Bus.class;
            case 4 -> Airplane.class;
            case 5 -> CargoShip.class;
            default -> null;
        };
        if (vehicleClass != null) {
            displaySearchResults(fleetManager.searchByType(vehicleClass));
        }
    }

    private static void performSearchByCapability() {
        System.out.println("\n1. Fuel-Consuming 2. Cargo Carriers 3. Passenger Carriers");
        int choice = readIntegerInput("Enter choice (1-3): ");
        Class<?> capabilityClass = switch (choice) {
            case 1 -> FuelConsumable.class;
            case 2 -> CargoCarrier.class;
            case 3 -> PassengerCarrier.class;
            default -> null;
        };
        if (capabilityClass != null) {
            displaySearchResults(fleetManager.searchByType(capabilityClass));
        }
    }

    private static void performSearchByMaintenance() {
        displaySearchResults(fleetManager.getVehiclesNeedingMaintenance());
    }

    private static void handleListMaintenance() {
        System.out.println("MAINTENANCE NEEDS");
        performSearchByMaintenance();
    }

    private static void handleDisplayFleetSummary() {
        System.out.println("FLEET SUMMARY");
        fleetManager.displayFleetSummary();
    }

    private static void handleSortFleet() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("SORT FLEET");
        System.out.println("Choose sorting criterion:");
        System.out.println(" 1. By Max Speed (Fastest First)");
        System.out.println(" 2. By Max Speed (Slowest First)");
        System.out.println(" 3. By Fuel Efficiency (Best First)");
        System.out.println(" 4. By Fuel Efficiency (Worst First)");
        System.out.println(" 5. By Model Name (A-Z)");
        System.out.println(" 6. By Vehicle ID (A-Z)");
        System.out.println(" 7. By Mileage (Highest First)");
        System.out.println(" 8. By Mileage (Lowest First)");
        System.out.println(" 9. By Vehicle Type (A-Z)");
        int sortChoice = readIntegerInput("Enter choice (1-9): ");
        Comparator<Vehicle> selectedComparator = switch (sortChoice) {
            case 1 -> VehicleComparators.BY_MAX_SPEED_DESC;
            case 2 -> VehicleComparators.BY_MAX_SPEED_ASC;
            case 3 -> VehicleComparators.BY_FUEL_EFFICIENCY_DESC;
            case 4 -> VehicleComparators.BY_FUEL_EFFICIENCY_ASC;
            case 5 -> VehicleComparators.BY_MODEL_NAME;
            case 6 -> VehicleComparators.BY_ID;
            case 7 -> VehicleComparators.BY_MILEAGE_DESC;
            case 8 -> VehicleComparators.BY_MILEAGE_ASC;
            case 9 -> VehicleComparators.BY_TYPE;
            default -> null;
        };
        if (selectedComparator != null) {
            fleetManager.displaySortedFleet(selectedComparator);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void handleDisplayDistinctModels() {
        System.out.println("DISTINCT MODELS");
        fleetManager.displayDistinctModels();
    }

    private static void handleDisplayDistinctTypes() {
        System.out.println("DISTINCT VEHICLE TYPES");
        Set<String> distinctTypes = fleetManager.getDistinctTypes();
        if (distinctTypes.isEmpty()) {
            System.out.println("No vehicle types in fleet");
            return;
        }
        System.out.println("\nTotal: " + distinctTypes.size());
        int index = 1;
        for (String type : distinctTypes) {
            int vehicleCount = fleetManager.searchByType(getVehicleClassForType(type)).size();
            System.out.println(index++ + ". " + type + " (" + vehicleCount + " vehicles)");
        }
    }

    private static void handleDisplayStatistics() {
        System.out.println("FLEET STATISTICS");
        fleetManager.displayFleetStatistics();
    }

    private static void handleDisplayAnalysis() {
        System.out.println("COMPREHENSIVE ANALYSIS");
        String analysisReport = fleetManager.generateAnalysisReport();
        System.out.println(analysisReport);
        if (confirmAction("Save analysis report to file?")) {
            String filename = readStringInput("Enter filename (without extension): ");
            try (var writer = new java.io.PrintWriter(new java.io.FileWriter(filename + "_analysis.txt"))) {
                writer.println(analysisReport);
                System.out.println("Analysis report saved to " + filename + "_analysis.txt");
            } catch (Exception e) {
                System.out.println("Error saving report: " + e.getMessage());
            }
        }
    }

    private static void handleFindExtremeVehicles() {
        if (fleetManager.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("EXTREME VEHICLES FINDER");
        System.out.println("Choose what to find:");
        System.out.println(" 1. Fastest Vehicle");
        System.out.println(" 2. Slowest Vehicle");
        System.out.println(" 3. Most Fuel-Efficient Vehicle");
        System.out.println(" 4. Least Fuel-Efficient Vehicle");
        System.out.println(" 5. Show All");
        int findChoice = readIntegerInput("Enter choice (1-5): ");
        System.out.println();
        switch (findChoice) {
            case 1 -> showVehicleDetails("FASTEST VEHICLE", fleetManager.getFastestVehicle());
            case 2 -> showVehicleDetails("SLOWEST VEHICLE", fleetManager.getSlowestVehicle());
            case 3 -> showVehicleDetails("MOST EFFICIENT VEHICLE", fleetManager.getMostEfficientVehicle());
            case 4 -> showVehicleDetails("LEAST EFFICIENT VEHICLE", fleetManager.getLeastEfficientVehicle());
            case 5 -> showAllExtremeVehicles();
            default -> System.out.println("Invalid choice.");
        }
    }

    private static void showAllExtremeVehicles() {
        showVehicleDetails("FASTEST VEHICLE", fleetManager.getFastestVehicle());
        System.out.println();
        showVehicleDetails("SLOWEST VEHICLE", fleetManager.getSlowestVehicle());
        System.out.println();
        showVehicleDetails("MOST EFFICIENT VEHICLE", fleetManager.getMostEfficientVehicle());
        System.out.println();
        showVehicleDetails("LEAST EFFICIENT VEHICLE", fleetManager.getLeastEfficientVehicle());
    }

    private static void showVehicleDetails(String title, Vehicle vehicle) {
        System.out.println(title);
        if (vehicle != null) {
            vehicle.displayInfo();
        } else {
            System.out.println("No vehicle found.");
        }
    }

    private static void displaySearchResults(ArrayList<Vehicle> results) {
        if (results.isEmpty()) {
            System.out.println("\nNo vehicles found.");
        } else {
            System.out.println("\nFound " + results.size() + " vehicle(s):");
            for (Vehicle v : results) {
                v.displayInfo();
                System.out.println();
            }
        }
    }

    private static Class<?> getVehicleClassForType(String typeName) {
        return switch (typeName) {
            case "Car" -> Car.class;
            case "Truck" -> Truck.class;
            case "Bus" -> Bus.class;
            case "Airplane" -> Airplane.class;
            case "CargoShip" -> CargoShip.class;
            default -> Vehicle.class;
        };
    }

    private static void performExit() {
        System.out.println("\nEXIT");
        if (!fleetManager.isEmpty() && confirmAction("Save current fleet before exit?")) {
            String filename = readStringInput("Enter filename (without extension): ");
            fleetManager.saveToFile(filename + ".csv");
        }
        System.out.println("\nThank you for using Fleet Management System!");
        System.out.println("Goodbye!\n");
        scanner.close();
        System.exit(0);
    }

    private static boolean confirmAction(String message) {
        return readStringInput(message + " (y/n): ").equalsIgnoreCase("y");
    }

    private static int readIntegerInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static double readDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value >= 0) {
                    return value;
                } else {
                    System.out.println("Value cannot be negative.");
                }
            } catch (Exception e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static String readStringInput(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty.");
            }
        } while (input.isEmpty());
        return input;
    }
}
