package com.fleet.vehicles.water;

import com.fleet.exceptions.*;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.WaterVehicle;

public class CargoShip extends WaterVehicle implements CargoCarrier, Maintainable {

    private final double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;
    private double fuelLevel;
    private final boolean hasFuelSystem;

    private static final double DEFAULT_MAX_SPEED = 40.0;
    private static final boolean DEFAULT_HAS_SAIL = true;
    private static final double DEFAULT_CARGO_CAPACITY = 50000.0;
    private static final double MOTOR_FUEL_EFFICIENCY = 4.0;

    // Constructor initializes cargo ship with default specifications
    public CargoShip(String id, String model) throws InvalidOperationException {
        super(id, model, DEFAULT_MAX_SPEED, DEFAULT_HAS_SAIL);
        this.cargoCapacity = DEFAULT_CARGO_CAPACITY;
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
        this.hasFuelSystem = false;
        this.fuelLevel = 0;
    }

    // Constructor initializes cargo ship with custom specifications
    public CargoShip(String id, String model, double maxSpeed, boolean hasSail,
                     boolean hasFuelSystem, double cargoCapacity) throws InvalidOperationException {
        super(id, model, maxSpeed, hasSail);

        if (cargoCapacity < 10000 || cargoCapacity > 200000)
            throw new InvalidOperationException("Capacity must be 10000 to 200000 kg");
        if (!hasSail && !hasFuelSystem)
            throw new InvalidOperationException("Must have sail or fuel system");

        this.cargoCapacity = cargoCapacity;
        this.currentCargo = 0;
        this.maintenanceNeeded = false;
        this.hasFuelSystem = hasFuelSystem;
        this.fuelLevel = 0;
    }

    // Moves cargo ship by consuming fuel if using motor and updating mileage
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative");
        if (distance == 0) return;

        String propulsion = determinePropulsionMethod(distance);

        if (propulsion.contains("Motor") && hasFuelSystem) {
            double fuelNeeded = distance / calculateFuelEfficiency();
            if (fuelLevel < fuelNeeded)
                throw new InsufficientFuelException(
                        String.format("Need %.2f L, have %.2f L", fuelNeeded, fuelLevel)
                );
            fuelLevel -= fuelNeeded;
        }

        System.out.printf("CargoShip %s sailing %.1f km with %.0f kg cargo using %s%n",
                getId(), distance, currentCargo, propulsion);

        updateMileage(distance);
        if (needsMaintenance()) scheduleMaintenance();
    }

    // Calculates fuel efficiency adjusted for cargo load percentage
    public double calculateFuelEfficiency() {
        if (!hasFuelSystem) return 0;
        double loadFactor = 1 - getCargoLoadPercentage() * 0.15;
        return MOTOR_FUEL_EFFICIENCY * loadFactor;
    }

    // Determines which propulsion method will be used for the journey
    private String determinePropulsionMethod(double distance) {
        if (hasSail() && !hasFuelSystem) return "Sail Only";
        if (!hasSail() && hasFuelSystem) return "Motor Only";

        if (hasSail() && hasFuelSystem) {
            double fuelNeeded = distance / calculateFuelEfficiency();
            if (fuelLevel >= fuelNeeded * 1.2) {
                return "Hybrid Motor and Sail";
            } else {
                return "Sail for Fuel Saving";
            }
        }

        return "Unknown";
    }

    // Loads cargo onto the ship
    public void loadCargo(double weight) throws OverloadException, InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cargo cannot be negative");

        if (currentCargo + weight > cargoCapacity)
            throw new OverloadException("Exceeds cargo capacity");

        currentCargo += weight;
    }

    // Unloads cargo from the ship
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

    // Schedules maintenance for the ship
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }

    // Checks if ship requires maintenance
    public boolean needsMaintenance() {
        return getCurrentMileage() > getMaintenanceInterval() || maintenanceNeeded;
    }

    // Performs maintenance and resets maintenance flag
    public void performMaintenance() {
        maintenanceNeeded = false;
    }

    // Adds fuel to the ship tank
    public void refuel(double amount) throws InvalidOperationException {
        if (!hasFuelSystem) throw new InvalidOperationException("No fuel system on this ship");
        if (amount <= 0) throw new InvalidOperationException("Fuel must be positive");
        fuelLevel += amount;
    }

    // Returns the current fuel level
    public double getFuelLevel() {
        return fuelLevel;
    }

    // Returns whether ship has fuel system
    public boolean hasFuelSystem() {
        return hasFuelSystem;
    }

    // Returns the vessel type category
    public String getVesselCategory() {
        return "Cargo Ship";
    }

    // Estimates maximum travel range based on fuel or returns unlimited for sail
    public double estimateRange() {
        if (!hasFuelSystem || fuelLevel == 0) return Double.POSITIVE_INFINITY;
        return fuelLevel * calculateFuelEfficiency();
    }

    // Converts speed from kilometers per hour to knots
    private double kmhToKnots(double kmh) {
        return kmh * 0.539957;
    }

    // Returns comprehensive cargo ship status report as formatted string
    public String getCargoShipStatus() {
        String rangeInfo;
        if (estimateRange() == Double.POSITIVE_INFINITY) {
            rangeInfo = "Unlimited with Sail";
        } else {
            rangeInfo = String.format("%.0f km", estimateRange());
        }

        String fuelInfo = hasFuelSystem ? String.format("%.1f L", fuelLevel) : "Sail Only";
        String maintenanceStatus = needsMaintenance() ? "Needed" : "OK";

        return String.format(
                "Cargo Ship Report%nID: %s, Model: %s%nType: %s%nFuel: %s, Range: %s%nCargo: %.1f/%.1f kg, Load: %.1f percent%nMileage: %.1f km, Maintenance: %s%nSpeed: %.1f km/h, Speed: %.1f knots",
                getId(), getModel(), getVesselCategory(),
                fuelInfo, rangeInfo,
                currentCargo, cargoCapacity, getCargoLoadPercentage() * 100,
                getCurrentMileage(), maintenanceStatus,
                getMaxSpeed(), kmhToKnots(getMaxSpeed())
        );
    }

    // Displays comprehensive cargo ship information
    @Override
    public void displayInfo() {
        super.displayInfo();

        String fuelInfo = hasFuelSystem ? String.format("%.1f L", fuelLevel) : "Sail Only";
        String rangeInfo;
        if (estimateRange() == Double.POSITIVE_INFINITY) {
            rangeInfo = "Unlimited";
        } else {
            rangeInfo = String.format("%.0f km", estimateRange());
        }

        String maintenanceStatus = needsMaintenance() ? "Needed" : "OK";

        System.out.printf("Fuel: %s, Cargo: %.1f/%.1f kg, Range: %s, Maintenance: %s%n",
                fuelInfo, currentCargo, cargoCapacity, rangeInfo, maintenanceStatus);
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

    // Sets the current mileage for the ship
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) throw new InvalidOperationException("Mileage cannot be negative");
        super.setCurrentMileage(mileage);
    }
}
