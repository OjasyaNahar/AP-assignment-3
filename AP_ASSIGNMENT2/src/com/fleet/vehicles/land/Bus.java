package com.fleet.vehicles.land;

import com.fleet.exceptions.*;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.LandVehicle;

public class Bus extends LandVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {

    private double fuelLevel;
    private final int passengerCapacity;
    private int currentPassengers;
    private final double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;

    private static final double DEFAULT_MAX_SPEED = 60.0;
    private static final int DEFAULT_WHEELS = 6;
    private static final int DEFAULT_PASSENGER_CAPACITY = 50;
    private static final double DEFAULT_CARGO_CAPACITY = 500.0;
    private static final double FUEL_EFFICIENCY = 10.0;

    // Constructor initializes bus with default specifications
    public Bus(String id, String model) throws InvalidOperationException {
        super(id, model, DEFAULT_MAX_SPEED, DEFAULT_WHEELS);
        this.fuelLevel = 0.0;
        this.passengerCapacity = DEFAULT_PASSENGER_CAPACITY;
        this.currentPassengers = 0;
        this.cargoCapacity = DEFAULT_CARGO_CAPACITY;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    // Constructor initializes bus with custom specifications
    public Bus(String id, String model, double maxSpeed, int passengerCapacity, double cargoCapacity)
            throws InvalidOperationException {
        super(id, model, maxSpeed, DEFAULT_WHEELS);

        if (passengerCapacity < 10 || passengerCapacity > 100)
            throw new InvalidOperationException("Passenger capacity must be 10-100");
        if (cargoCapacity < 100 || cargoCapacity > 2000)
            throw new InvalidOperationException("Cargo capacity must be 100-2000 kg");

        this.fuelLevel = 0.0;
        this.passengerCapacity = passengerCapacity;
        this.currentPassengers = 0;
        this.cargoCapacity = cargoCapacity;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    // Moves bus by consuming fuel and updating mileage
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

        System.out.printf("Bus %s moving %.1f km with %d passengers and %.1f kg cargo%n",
                getId(), distance, currentPassengers, currentCargo);

        if (needsMaintenance()) scheduleMaintenance();
    }

    // Calculates fuel efficiency adjusted for passenger and cargo load
    public double calculateFuelEfficiency() {
        double passengerFactor = 1.0 - (currentPassengers * 0.005);
        double cargoFactor = 1.0 - (getCargoLoadPercentage() * 0.05);
        return FUEL_EFFICIENCY * passengerFactor * cargoFactor;
    }

    // Adds fuel to the bus tank
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Fuel must be positive");
        fuelLevel += amount;
        System.out.printf("Bus %s refueled %.1f L, total %.1f L%n", getId(), amount, fuelLevel);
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

    // Boards passengers onto the bus
    public void boardPassengers(int count) throws OverloadException, InvalidOperationException {
        if (count < 0) throw new InvalidOperationException("Passenger count cannot be negative");
        if (count == 0) return;

        if (currentPassengers + count > passengerCapacity)
            throw new OverloadException("Cannot board that many passengers");

        currentPassengers += count;
    }

    // Disembarks passengers from the bus
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count < 0 || count > currentPassengers)
            throw new InvalidOperationException("Invalid passenger count for disembark");
        currentPassengers -= count;
    }

    // Returns the maximum passenger capacity
    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    // Returns the current passenger count
    public int getCurrentPassengers() {
        return currentPassengers;
    }

    // Loads cargo onto the bus
    public void loadCargo(double weight) throws OverloadException, InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cargo cannot be negative");
        if (weight == 0) return;

        if (currentCargo + weight > cargoCapacity)
            throw new OverloadException("Cargo exceeds capacity");

        currentCargo += weight;
    }

    // Unloads cargo from the bus
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight < 0 || weight > currentCargo)
            throw new InvalidOperationException("Invalid cargo weight");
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

    // Schedules maintenance for the bus
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }

    // Checks if bus requires maintenance
    public boolean needsMaintenance() {
        return getCurrentMileage() > getMaintenanceInterval() || maintenanceNeeded;
    }

    // Performs maintenance and resets maintenance flag
    public void performMaintenance() {
        maintenanceNeeded = false;
    }

    // Calculates passenger occupancy as percentage
    public double getOccupancyPercentage() {
        return passengerCapacity == 0 ? 0.0 : (double) currentPassengers / passengerCapacity;
    }

    // Calculates cargo load as percentage
    public double getCargoLoadPercentage() {
        return cargoCapacity == 0 ? 0.0 : currentCargo / cargoCapacity;
    }

    // Estimates maximum travel range based on current fuel
    public double estimateRange() {
        return fuelLevel * calculateFuelEfficiency();
    }

    // Calculates overall capacity utilization weighted by type
    public double getOverallCapacityUtilization() {
        return getOccupancyPercentage() * 0.8 + getCargoLoadPercentage() * 0.2;
    }

    // Provides operational recommendation based on utilization
    public String getOperationalRecommendation() {
        double utilization = getOverallCapacityUtilization();

        if (utilization < 0.3) return "Low Utilization";
        if (utilization < 0.6) return "Moderate Utilization";
        if (utilization < 0.8) return "Good Utilization";
        if (utilization < 0.95) return "High Utilization";
        return "At Capacity";
    }

    // Checks if bus can handle expected route requirements
    public boolean isSuitableForRoute(int expectedPassengers, double expectedCargo) {
        return expectedPassengers <= passengerCapacity && expectedCargo <= cargoCapacity;
    }

    // Returns comprehensive bus status report as formatted string
    public String getBusStatus() {
        return String.format(
                "Bus Report%nID: %s, Model: %s%nFuel: %.1f L, Range: %.0f km%nPassengers: %d/%d%nCargo: %.1f/%.1f kg%nMileage: %.1f km, Maintenance: %s%nEfficiency: %.1f km/L, Max Speed: %.0f km/h%nUtilization: %.1f percent, Recommendation: %s",
                getId(), getModel(),
                fuelLevel, estimateRange(),
                currentPassengers, passengerCapacity,
                currentCargo, cargoCapacity,
                getCurrentMileage(), needsMaintenance() ? "Needed" : "OK",
                calculateFuelEfficiency(), getMaxSpeed(),
                getOverallCapacityUtilization() * 100,
                getOperationalRecommendation()
        );
    }

    // Displays comprehensive bus information
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Fuel: %.1f L, Passengers: %d/%d, Cargo: %.1f/%.1f, Range: %.0f km, Maintenance: %s%n",
                fuelLevel, currentPassengers, passengerCapacity,
                currentCargo, cargoCapacity, estimateRange(),
                needsMaintenance() ? "Needed" : "OK");
    }

    // Sets the fuel level to specified amount
    public void setFuelLevel(double fuel) throws InvalidOperationException {
        if (fuel < 0) throw new InvalidOperationException("Fuel cannot be negative");
        this.fuelLevel = fuel;
    }

    // Sets the current passenger count
    public void setCurrentPassengers(int passengers) throws InvalidOperationException {
        if (passengers < 0 || passengers > passengerCapacity)
            throw new InvalidOperationException("Invalid passenger count");
        this.currentPassengers = passengers;
    }

    // Sets the current cargo weight
    public void setCurrentCargo(double cargo) throws InvalidOperationException {
        if (cargo < 0 || cargo > cargoCapacity)
            throw new InvalidOperationException("Invalid cargo weight");
        this.currentCargo = cargo;
    }

    // Sets the current mileage for the bus
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) throw new InvalidOperationException("Mileage cannot be negative");
        super.setCurrentMileage(mileage);
    }
}
