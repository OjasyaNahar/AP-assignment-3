package com.fleet.vehicles.land;

import com.fleet.exceptions.*;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.LandVehicle;

public class Truck extends LandVehicle implements FuelConsumable, CargoCarrier, Maintainable {

    private double fuelLevel;
    private final double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;

    private static final double DEFAULT_MAX_SPEED = 80.0;
    private static final int DEFAULT_WHEELS = 6;
    private static final double DEFAULT_CARGO_CAPACITY = 5000.0;
    private static final double BASE_FUEL_EFFICIENCY = 8.0;
    private static final double HEAVY_LOAD_THRESHOLD = 0.5;
    private static final double HEAVY_LOAD_EFFICIENCY_REDUCTION = 0.1;

    // Constructor initializes truck with default specifications
    public Truck(String id, String model) throws InvalidOperationException {
        super(id, model, DEFAULT_MAX_SPEED, DEFAULT_WHEELS);
        this.fuelLevel = 0;
        this.cargoCapacity = DEFAULT_CARGO_CAPACITY;
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
    }

    // Constructor initializes truck with custom specifications
    public Truck(String id, String model, double maxSpeed, double cargoCapacity)
            throws InvalidOperationException {
        super(id, model, maxSpeed, DEFAULT_WHEELS);

        if (cargoCapacity < 1000 || cargoCapacity > 50000)
            throw new InvalidOperationException("Cargo capacity must be 1000-50000 kg");

        this.fuelLevel = 0;
        this.cargoCapacity = cargoCapacity;
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
    }

    // Moves truck by consuming fuel and updating mileage
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative");
        if (distance == 0) return;

        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelNeeded)
            throw new InsufficientFuelException(
                    String.format("Need %.2f L, have %.2f L", fuelNeeded, fuelLevel)
            );

        fuelLevel -= fuelNeeded;
        updateMileage(distance);

        String loadType = isHeavilyLoaded() ? "Heavy" : "Light";
        System.out.printf("Truck %s driving %.1f km with %.1f kg cargo, Load: %s%n",
                getId(), distance, currentCargo, loadType);

        if (needsMaintenance()) scheduleMaintenance();
    }

    // Calculates fuel efficiency based on cargo load weight
    public double calculateFuelEfficiency() {
        if (isHeavilyLoaded()) {
            double reduction = 1 - HEAVY_LOAD_EFFICIENCY_REDUCTION;
            return BASE_FUEL_EFFICIENCY * reduction;
        }
        return BASE_FUEL_EFFICIENCY;
    }

    // Checks if truck is carrying heavy cargo load
    public boolean isHeavilyLoaded() {
        return getCargoLoadPercentage() >= HEAVY_LOAD_THRESHOLD;
    }

    // Adds fuel to the truck tank
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Fuel must be positive");
        fuelLevel += amount;
        System.out.printf("Truck %s refueled %.1f L, total %.1f L%n", getId(), amount, fuelLevel);
    }

    // Returns the current fuel level
    public double getFuelLevel() {
        return fuelLevel;
    }

    // Consumes fuel for given distance and returns amount consumed
    public double consumeFuel(double distance) throws InsufficientFuelException {
        if (distance <= 0) return 0.0;

        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelNeeded)
            throw new InsufficientFuelException(
                    String.format("Need %.2f L, have %.2f L", fuelNeeded, fuelLevel)
            );

        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    // Loads cargo onto the truck
    public void loadCargo(double weight) throws OverloadException, InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cargo cannot be negative");

        if (currentCargo + weight > cargoCapacity)
            throw new OverloadException("Exceeds cargo capacity");

        currentCargo += weight;
    }

    // Unloads cargo from the truck
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cargo cannot be negative");
        if (weight > currentCargo)
            throw new InvalidOperationException("Cannot unload more than current cargo");

        currentCargo -= weight;
    }

    // Returns the maximum cargo capacity
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    // Returns the current cargo weight
    public double getCurrentCargo() {
        return currentCargo;
    }

    // Schedules maintenance for the truck
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }

    // Checks if truck requires maintenance
    public boolean needsMaintenance() {
        return getCurrentMileage() >= getMaintenanceInterval() || maintenanceNeeded;
    }

    // Performs maintenance and resets maintenance flag
    public void performMaintenance() {
        maintenanceNeeded = false;
    }

    // Calculates total weight including cargo
    public double calculateTotalWeight(double emptyWeight) {
        return emptyWeight + currentCargo;
    }

    // Estimates maximum travel range based on current fuel
    public double estimateRange() {
        return fuelLevel * calculateFuelEfficiency();
    }

    // Returns payload utilization as percentage
    public double getPayloadUtilization() {
        return getCargoLoadPercentage() * 100;
    }

    // Returns comprehensive truck status report as formatted string
    public String getTruckStatus() {
        String loadStatus = isHeavilyLoaded() ? "Heavy" : "Light";
        String maintenanceStatus = needsMaintenance() ? "Needed" : "OK";

        return String.format(
                "Truck Report%nID: %s, Model: %s%nFuel: %.1f L, Range: %.0f km%nCargo: %.1f/%.1f kg, Utilization: %.1f percent%nLoad: %s%nMileage: %.1f km, Maintenance: %s%nEfficiency: %.1f km/L, Max Speed: %.0f km/h",
                getId(), getModel(),
                fuelLevel, estimateRange(),
                currentCargo, cargoCapacity, getPayloadUtilization(),
                loadStatus,
                getCurrentMileage(), maintenanceStatus,
                calculateFuelEfficiency(), getMaxSpeed()
        );
    }

    // Displays comprehensive truck information
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Fuel: %.1f L, Cargo: %.1f/%.1f kg, Range: %.0f km, Maintenance: %s%n",
                fuelLevel, currentCargo, cargoCapacity, estimateRange(),
                needsMaintenance() ? "Needed" : "OK");
    }

    // Sets the fuel level to specified amount
    public void setFuelLevel(double fuel) throws InvalidOperationException {
        if (fuel < 0) throw new InvalidOperationException("Fuel cannot be negative");
        this.fuelLevel = fuel;
    }

    // Sets the current cargo weight
    public void setCurrentCargo(double cargo) throws InvalidOperationException {
        if (cargo < 0 || cargo > cargoCapacity)
            throw new InvalidOperationException("Invalid cargo weight");
        this.currentCargo = cargo;
    }

    // Sets the current mileage for the truck
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) throw new InvalidOperationException("Mileage cannot be negative");
        super.setCurrentMileage(mileage);
    }
}
