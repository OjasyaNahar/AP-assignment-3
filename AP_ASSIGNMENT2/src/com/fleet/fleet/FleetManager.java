package com.fleet.fleet;

import java.io.*;
import java.util.*;
import com.fleet.exceptions.*;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.Vehicle;
import com.fleet.vehicles.land.*;
import com.fleet.vehicles.air.*;
import com.fleet.vehicles.water.*;
import com.fleet.utils.FleetAnalyzer;
import com.fleet.utils.VehicleComparators;

public class FleetManager {
    private final ArrayList<Vehicle> fleet;
    private int operationCount;

    public FleetManager() {
        fleet = new ArrayList<>();
        operationCount = 0;
    }

    public void addVehicle(Vehicle vehicle) throws InvalidOperationException {
        if (vehicle == null) throw new InvalidOperationException("Cannot add null vehicle");
        for (Vehicle existingVehicle : fleet) {
            if (existingVehicle.getId().equals(vehicle.getId())) {
                throw new InvalidOperationException("Vehicle with ID " + vehicle.getId() + " already exists");
            }
        }
        fleet.add(vehicle);
        operationCount++;
        System.out.println("Vehicle " + vehicle.getId() + " (" + vehicle.getClass().getSimpleName() + ") added. Total: " + fleet.size());
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty()) throw new InvalidOperationException("Vehicle ID cannot be null or empty");
        Vehicle targetVehicle = null;
        for (Vehicle v : fleet) {
            if (v.getId().equals(id)) {
                targetVehicle = v;
                break;
            }
        }
        if (targetVehicle == null) throw new InvalidOperationException("Vehicle with ID " + id + " not found");
        fleet.remove(targetVehicle);
        operationCount++;
        System.out.println("Vehicle " + id + " removed. Remaining: " + fleet.size());
    }

    public void startAllJourneys(double distance) {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles to start journeys");
            return;
        }
        System.out.println("Starting journeys for " + distance + " km");
        int successfulJourneys = 0, failedJourneys = 0;
        for (Vehicle v : fleet) {
            try {
                v.move(distance);
                successfulJourneys++;
            } catch (InvalidOperationException | InsufficientFuelException e) {
                System.out.println(v.getId() + " failed: " + e.getMessage());
                failedJourneys++;
            }
        }
        operationCount++;
        System.out.println("Journey Summary: " + successfulJourneys + " successful, " + failedJourneys + " failed");
    }

    public double getTotalFuelConsumption(double distance) {
        double fuelSum = 0.0;
        int vehicleCount = 0;
        for (Vehicle v : fleet) {
            if (v instanceof FuelConsumable) {
                try {
                    fuelSum += distance / v.calculateFuelEfficiency();
                    vehicleCount++;
                } catch (Exception e) {
                    System.out.println("Fuel error for " + v.getId() + ": " + e.getMessage());
                }
            }
        }
        System.out.println("Total fuel for " + distance + " km: " + fuelSum + " L (" + vehicleCount + " vehicles)");
        return fuelSum;
    }

    public void maintainAll() {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles to maintain");
            return;
        }
        int maintainedCount = 0;
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable m) {
                if (m.needsMaintenance()) {
                    m.performMaintenance();
                    maintainedCount++;
                }
            }
        }
        operationCount++;
        if (maintainedCount == 0) System.out.println("No vehicles required maintenance");
        else System.out.println("Maintenance done on " + maintainedCount + " vehicles");
    }

    public void boardPassengersOnVehicle(String vehicleId, int passengerCount) throws InvalidOperationException, OverloadException {
        Vehicle vehicle = findVehicleById(vehicleId);
        if (vehicle == null) {
            throw new InvalidOperationException("Vehicle with ID " + vehicleId + " not found");
        }
        if (!(vehicle instanceof PassengerCarrier)) {
            throw new InvalidOperationException("Vehicle " + vehicleId + " cannot carry passengers");
        }
        PassengerCarrier passengerVehicle = (PassengerCarrier) vehicle;
        passengerVehicle.boardPassengers(passengerCount);
        operationCount++;
        System.out.println(passengerCount + " passenger(s) boarded on " + vehicleId +
                ". Current: " + passengerVehicle.getCurrentPassengers() +
                "/" + passengerVehicle.getPassengerCapacity());
    }

    public void disembarkPassengersFromVehicle(String vehicleId, int passengerCount) throws InvalidOperationException {
        Vehicle vehicle = findVehicleById(vehicleId);
        if (vehicle == null) {
            throw new InvalidOperationException("Vehicle with ID " + vehicleId + " not found");
        }
        if (!(vehicle instanceof PassengerCarrier)) {
            throw new InvalidOperationException("Vehicle " + vehicleId + " cannot carry passengers");
        }
        PassengerCarrier passengerVehicle = (PassengerCarrier) vehicle;
        passengerVehicle.disembarkPassengers(passengerCount);
        operationCount++;
        System.out.println(passengerCount + " passenger(s) disembarked from " + vehicleId +
                ". Current: " + passengerVehicle.getCurrentPassengers() +
                "/" + passengerVehicle.getPassengerCapacity());
    }

    public void loadCargoOnVehicle(String vehicleId, double cargoWeight) throws InvalidOperationException, OverloadException {
        Vehicle vehicle = findVehicleById(vehicleId);
        if (vehicle == null) {
            throw new InvalidOperationException("Vehicle with ID " + vehicleId + " not found");
        }
        if (!(vehicle instanceof CargoCarrier)) {
            throw new InvalidOperationException("Vehicle " + vehicleId + " cannot carry cargo");
        }
        CargoCarrier cargoVehicle = (CargoCarrier) vehicle;
        cargoVehicle.loadCargo(cargoWeight);
        operationCount++;
        System.out.printf("%.1f kg cargo loaded on %s. Current: %.1f/%.1f kg%n",
                cargoWeight, vehicleId, cargoVehicle.getCurrentCargo(),
                cargoVehicle.getCargoCapacity());
    }

    public void unloadCargoFromVehicle(String vehicleId, double cargoWeight) throws InvalidOperationException {
        Vehicle vehicle = findVehicleById(vehicleId);
        if (vehicle == null) {
            throw new InvalidOperationException("Vehicle with ID " + vehicleId + " not found");
        }
        if (!(vehicle instanceof CargoCarrier)) {
            throw new InvalidOperationException("Vehicle " + vehicleId + " cannot carry cargo");
        }
        CargoCarrier cargoVehicle = (CargoCarrier) vehicle;
        cargoVehicle.unloadCargo(cargoWeight);
        operationCount++;
        System.out.printf("%.1f kg cargo unloaded from %s. Current: %.1f/%.1f kg%n",
                cargoWeight, vehicleId, cargoVehicle.getCurrentCargo(),
                cargoVehicle.getCargoCapacity());
    }

    public ArrayList<Vehicle> searchByType(Class<?> type) {
        ArrayList<Vehicle> matchingVehicles = new ArrayList<>();
        for (Vehicle v : fleet) if (type.isInstance(v)) matchingVehicles.add(v);
        System.out.println("Search for " + type.getSimpleName() + ": Found " + matchingVehicles.size());
        return matchingVehicles;
    }

    public ArrayList<FuelConsumable> getFuelConsumingVehicles() {
        ArrayList<FuelConsumable> fuelVehicles = new ArrayList<>();
        for (Vehicle v : fleet) if (v instanceof FuelConsumable fc) fuelVehicles.add(fc);
        return fuelVehicles;
    }

    public ArrayList<CargoCarrier> getCargoCarriers() {
        ArrayList<CargoCarrier> cargoVehicles = new ArrayList<>();
        for (Vehicle v : fleet) if (v instanceof CargoCarrier cc) cargoVehicles.add(cc);
        return cargoVehicles;
    }

    public ArrayList<PassengerCarrier> getPassengerCarriers() {
        ArrayList<PassengerCarrier> passengerVehicles = new ArrayList<>();
        for (Vehicle v : fleet) if (v instanceof PassengerCarrier pc) passengerVehicles.add(pc);
        return passengerVehicles;
    }

    public void sortFleetByEfficiency() {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles to sort");
            return;
        }
        fleet.sort(null);
        operationCount++;
        System.out.println("Fleet sorted by efficiency:");
        for (int i = 0; i < Math.min(fleet.size(), 3); i++) {
            Vehicle v = fleet.get(i);
            System.out.println((i + 1) + ". " + v.getId() + ": " + v.calculateFuelEfficiency() + " km/L");
        }
        if (fleet.size() > 3) System.out.println("... and " + (fleet.size() - 3) + " more");
    }

    public ArrayList<Vehicle> getVehiclesNeedingMaintenance() {
        ArrayList<Vehicle> maintenanceRequired = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable m) {
                if (m.needsMaintenance()) maintenanceRequired.add(v);
            }
        }
        return maintenanceRequired;
    }

    public String generateReport() {
        StringBuilder reportBuilder = new StringBuilder();
        reportBuilder.append("=== FLEET STATUS REPORT ===\n");
        reportBuilder.append("Total Vehicles: ").append(fleet.size()).append("\n");
        reportBuilder.append("Operations Performed: ").append(operationCount).append("\n\n");
        if (fleet.isEmpty()) {
            reportBuilder.append("No vehicles in fleet.\n");
            return reportBuilder.toString();
        }
        Map<String, Integer> typeCount = new HashMap<>();
        double mileageSum = 0.0, efficiencySum = 0.0;
        int efficiencyCount = 0;
        for (Vehicle v : fleet) {
            String vehicleType = v.getClass().getSimpleName();
            typeCount.put(vehicleType, typeCount.getOrDefault(vehicleType, 0) + 1);
            mileageSum += v.getCurrentMileage();
            double efficiency = v.calculateFuelEfficiency();
            if (efficiency > 0) {
                efficiencySum += efficiency;
                efficiencyCount++;
            }
        }
        reportBuilder.append("VEHICLE BREAKDOWN:\n");
        for (Map.Entry<String, Integer> entry : typeCount.entrySet())
            reportBuilder.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        reportBuilder.append("\nFLEET STATISTICS:\n");
        reportBuilder.append("  Total Mileage: ").append(mileageSum).append(" km\n");
        reportBuilder.append("  Avg Mileage per Vehicle: ").append(fleet.size() > 0 ? mileageSum / fleet.size() : 0).append(" km\n");
        if (efficiencyCount > 0)
            reportBuilder.append("  Avg Fuel Efficiency: ").append(efficiencySum / efficiencyCount).append(" km/L\n");
        reportBuilder.append("\nCAPABILITY BREAKDOWN:\n");
        reportBuilder.append("  Fuel-Consuming: ").append(getFuelConsumingVehicles().size()).append("\n");
        reportBuilder.append("  Cargo Carriers: ").append(getCargoCarriers().size()).append("\n");
        reportBuilder.append("  Passenger Carriers: ").append(getPassengerCarriers().size()).append("\n");
        int maintenanceNeeded = getVehiclesNeedingMaintenance().size();
        reportBuilder.append("\nMAINTENANCE STATUS:\n");
        reportBuilder.append("  Needing Maintenance: ").append(maintenanceNeeded).append("\n");
        reportBuilder.append("  In Good Condition: ").append(fleet.size() - maintenanceNeeded).append("\n");
        return reportBuilder.toString();
    }

    public void refuelAll(double fuelAmount) {
        if (fuelAmount <= 0) {
            System.out.println("Invalid fuel amount");
            return;
        }
        int refueledCount = 0;
        for (Vehicle v : fleet) {
            if (v instanceof FuelConsumable fc) {
                try {
                    fc.refuel(fuelAmount);
                    refueledCount++;
                } catch (InvalidOperationException e) {
                    System.out.println("Refuel failed for " + v.getId() + ": " + e.getMessage());
                }
            }
        }
        operationCount++;
        System.out.println("Refueling completed: " + refueledCount + " vehicles");
    }

    public void saveToFile(String filename) {
        try (PrintWriter fileWriter = new PrintWriter(new FileWriter(filename))) {
            fileWriter.println("Type,ID,Model,MaxSpeed,CurrentMileage,FuelLevel,Passengers,Cargo");
            for (Vehicle v : fleet) {
                String csvLine = v.getClass().getSimpleName() + "," +
                        v.getId() + "," +
                        v.getModel() + "," +
                        v.getMaxSpeed() + "," +
                        v.getCurrentMileage() + "," +
                        (v instanceof FuelConsumable fc ? fc.getFuelLevel() : 0) + "," +
                        (v instanceof PassengerCarrier pc ? pc.getCurrentPassengers() : 0) + "," +
                        (v instanceof CargoCarrier cc ? cc.getCurrentCargo() : 0);
                fileWriter.println(csvLine);
            }
            operationCount++;
            System.out.println("Fleet saved to " + filename + " (" + fleet.size() + " vehicles)");
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    public void loadFromFile(String filename) {
        try (BufferedReader fileReader = new BufferedReader(new FileReader(filename))) {
            ArrayList<Vehicle> loadedVehicles = new ArrayList<>();
            fileReader.readLine();
            String currentLine;
            int successCount = 0, lineNumber = 1;
            while ((currentLine = fileReader.readLine()) != null) {
                lineNumber++;
                try {
                    String[] fields = currentLine.split(",");
                    if (fields.length >= 8) {
                        Vehicle newVehicle = createVehicleFromType(fields[0].trim(), fields[1].trim(), fields[2].trim());
                        if (newVehicle != null) {
                            restoreVehicleState(newVehicle, Double.parseDouble(fields[4]), Double.parseDouble(fields[5]),
                                    Integer.parseInt(fields[6]), Double.parseDouble(fields[7]));
                            loadedVehicles.add(newVehicle);
                            successCount++;
                        }
                    } else {
                        System.out.println("Skipping line " + lineNumber + ": not enough fields");
                    }
                } catch (Exception e) {
                    System.out.println("Skipping line " + lineNumber + ": " + e.getMessage());
                }
            }
            fleet.clear();
            fleet.addAll(loadedVehicles);
            operationCount++;
            System.out.println("Fleet loaded from " + filename + " (" + successCount + " vehicles)");
        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }
    }

    private Vehicle createVehicleFromType(String type, String id, String model) throws InvalidOperationException {
        return switch (type) {
            case "Car" -> new Car(id, model);
            case "Truck" -> new Truck(id, model);
            case "Bus" -> new Bus(id, model);
            case "Airplane" -> new Airplane(id, model);
            case "CargoShip" -> new CargoShip(id, model);
            default -> {
                System.out.println("Unknown type: " + type);
                yield null;
            }
        };
    }

    private void restoreVehicleState(Vehicle v, double mileage, double fuel, int passengers, double cargo) {
        try {
            switch (v) {
                case Car carVehicle -> {
                    carVehicle.setCurrentMileage(mileage);
                    if (fuel > 0) carVehicle.setFuelLevel(fuel);
                    if (passengers > 0) carVehicle.setCurrentPassengers(passengers);
                }
                case Truck truckVehicle -> {
                    truckVehicle.setCurrentMileage(mileage);
                    if (fuel > 0) truckVehicle.setFuelLevel(fuel);
                    if (cargo > 0) truckVehicle.setCurrentCargo(cargo);
                }
                case Bus busVehicle -> {
                    busVehicle.setCurrentMileage(mileage);
                    if (fuel > 0) busVehicle.setFuelLevel(fuel);
                    if (passengers > 0) busVehicle.setCurrentPassengers(passengers);
                    if (cargo > 0) busVehicle.setCurrentCargo(cargo);
                }
                case Airplane airplaneVehicle -> {
                    airplaneVehicle.setCurrentMileage(mileage);
                    if (fuel > 0) airplaneVehicle.setFuelLevel(fuel);
                    if (passengers > 0) airplaneVehicle.setCurrentPassengers(passengers);
                    if (cargo > 0) airplaneVehicle.setCurrentCargo(cargo);
                }
                case CargoShip shipVehicle -> {
                    shipVehicle.setCurrentMileage(mileage);
                    if (fuel > 0) shipVehicle.setFuelLevel(fuel);
                    if (cargo > 0) shipVehicle.setCurrentCargo(cargo);
                }
                default -> {
                }
            }
        } catch (Exception e) {
            System.out.println("Could not restore " + v.getId() + ": " + e.getMessage());
        }
    }

    public ArrayList<Vehicle> getFleet() {
        return new ArrayList<>(fleet);
    }

    public int getFleetSize() {
        return fleet.size();
    }

    public boolean isEmpty() {
        return fleet.isEmpty();
    }

    public Vehicle findVehicleById(String id) {
        for (Vehicle v : fleet) if (v.getId().equals(id)) return v;
        return null;
    }

    public void displayFleetSummary() {
        if (fleet.isEmpty()) {
            System.out.println("Fleet is empty.");
            return;
        }
        System.out.println("Summary (" + fleet.size() + " vehicles)");
        for (Vehicle v : fleet) v.displayInfo();
    }

    public void sortFleetBy(Comparator<Vehicle> comparator) {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles to sort");
            return;
        }
        fleet.sort(comparator);
        operationCount++;
        System.out.println("Fleet sorted by: " + VehicleComparators.getComparatorDescription(comparator));
    }

    public void displaySortedFleet(Comparator<Vehicle> comparator) {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles to display");
            return;
        }
        ArrayList<Vehicle> sortedCopy = new ArrayList<>(fleet);
        sortedCopy.sort(comparator);
        System.out.println("\n=== SORTED FLEET ===");
        System.out.println("Sorted by: " + VehicleComparators.getComparatorDescription(comparator));
        for (int i = 0; i < sortedCopy.size(); i++) {
            Vehicle v = sortedCopy.get(i);
            System.out.printf("%d. %s (%s) | Model: %s | Speed: %.1f km/h | Efficiency: %.2f km/L | Mileage: %.1f km%n",
                    i + 1, v.getId(), v.getClass().getSimpleName(), v.getModel(),
                    v.getMaxSpeed(), v.calculateFuelEfficiency(), v.getCurrentMileage());
        }
    }

    public Set<String> getDistinctModels() {
        return FleetAnalyzer.getDistinctModels(fleet);
    }

    public Set<String> getDistinctTypes() {
        return FleetAnalyzer.getDistinctTypes(fleet);
    }

    public Vehicle getFastestVehicle() {
        return FleetAnalyzer.findFastestVehicle(fleet);
    }

    public Vehicle getSlowestVehicle() {
        return FleetAnalyzer.findSlowestVehicle(fleet);
    }

    public Vehicle getMostEfficientVehicle() {
        return FleetAnalyzer.findMostEfficientVehicle(fleet);
    }

    public Vehicle getLeastEfficientVehicle() {
        return FleetAnalyzer.findLeastEfficientVehicle(fleet);
    }

    public String generateAnalysisReport() {
        return FleetAnalyzer.generateAnalysisReport(fleet);
    }

    public void displayDistinctModels() {
        Set<String> modelSet = getDistinctModels();
        if (modelSet.isEmpty()) {
            System.out.println("No models in fleet");
            return;
        }
        System.out.println("\n=== DISTINCT MODELS ===");
        System.out.println("Total: " + modelSet.size());
        int index = 1;
        for (String modelName : modelSet) {
            System.out.println(index++ + ". " + modelName);
        }
    }

    public void displayFleetStatistics() {
        if (fleet.isEmpty()) {
            System.out.println("No vehicles in fleet");
            return;
        }
        System.out.println("\nFLEET STATISTICS");
        System.out.println("Total Vehicles: " + fleet.size());
        System.out.println("Distinct Models: " + getDistinctModels().size());
        System.out.println("Distinct Types: " + getDistinctTypes().size());
        Vehicle fastestVehicle = getFastestVehicle();
        if (fastestVehicle != null) {
            System.out.printf("Fastest: %s (%s) - %.1f km/h%n",
                    fastestVehicle.getId(), fastestVehicle.getClass().getSimpleName(), fastestVehicle.getMaxSpeed());
        }
        Vehicle slowestVehicle = getSlowestVehicle();
        if (slowestVehicle != null) {
            System.out.printf("Slowest: %s (%s) - %.1f km/h%n",
                    slowestVehicle.getId(), slowestVehicle.getClass().getSimpleName(), slowestVehicle.getMaxSpeed());
        }
        Vehicle topEfficiency = getMostEfficientVehicle();
        if (topEfficiency != null) {
            System.out.printf("Most Efficient: %s (%s) - %.2f km/L%n",
                    topEfficiency.getId(), topEfficiency.getClass().getSimpleName(),
                    topEfficiency.calculateFuelEfficiency());
        }
    }
}
