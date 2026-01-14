package com.fleet.vehicles.air;

import com.fleet.exceptions.*;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.AirVehicle;

public class Airplane extends AirVehicle implements FuelConsumable, PassengerCarrier, CargoCarrier, Maintainable {

    private double fuelLevel;
    private final int passengerCapacity;
    private int currentPassengers;
    private final double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;

    private static final double DEFAULT_MAX_SPEED = 800.0;
    private static final double DEFAULT_MAX_ALTITUDE = 12000.0;
    private static final int DEFAULT_PASSENGER_CAPACITY = 200;
    private static final double DEFAULT_CARGO_CAPACITY = 10000.0;
    private static final double FUEL_EFFICIENCY = 5.0;

    // Constructor initializes airplane with default specifications
    public Airplane(String id, String model) throws InvalidOperationException {
        super(id, model, DEFAULT_MAX_SPEED, DEFAULT_MAX_ALTITUDE);
        this.fuelLevel = 0.0;
        this.passengerCapacity = DEFAULT_PASSENGER_CAPACITY;
        this.currentPassengers = 0;
        this.cargoCapacity = DEFAULT_CARGO_CAPACITY;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    // Constructor initializes airplane with custom specifications
    public Airplane(String id, String model, double maxSpeed, double maxAltitude,
                    int passengerCapacity, double cargoCapacity) throws InvalidOperationException {
        super(id, model, maxSpeed, maxAltitude);

        if (passengerCapacity < 50 || passengerCapacity > 500)
            throw new InvalidOperationException("Passenger capacity must be 50-500");
        if (cargoCapacity < 5000 || cargoCapacity > 50000)
            throw new InvalidOperationException("Cargo capacity must be 5000-50000 kg");

        this.fuelLevel = 0.0;
        this.passengerCapacity = passengerCapacity;
        this.currentPassengers = 0;
        this.cargoCapacity = cargoCapacity;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
    }

    // Moves airplane by consuming fuel and updating mileage
    @Override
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
        double altitude = getOptimalCruisingAltitude();

        System.out.printf("Airplane %s flying %.1f km at %.0f m with %d passengers and %.0f kg cargo%n",
                getId(), distance, altitude, currentPassengers, currentCargo);

        if (needsMaintenance()) scheduleMaintenance();
    }

    // Calculates fuel efficiency based on weight load
    @Override
    public double calculateFuelEfficiency() {
        double totalWeight = currentPassengers * 70.0 + currentCargo;
        double maxWeight = passengerCapacity * 70.0 + cargoCapacity;
        double weightFactor = 1.0 - (totalWeight / maxWeight) * 0.2;
        return FUEL_EFFICIENCY * weightFactor;
    }

    // Adds fuel to the airplane tank
    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Fuel must be positive");
        fuelLevel += amount;
        System.out.printf("Airplane %s refueled %.1f L, total %.1f L%n", getId(), amount, fuelLevel);
    }

    // Returns the current fuel level
    @Override
    public double getFuelLevel() {
        return fuelLevel;
    }

    // Consumes fuel for given distance and returns amount consumed
    @Override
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

    // Boards passengers onto the airplane
    @Override
    public void boardPassengers(int count) throws OverloadException, InvalidOperationException {
        if (count < 0) throw new InvalidOperationException("Passenger count cannot be negative");

        if (currentPassengers + count > passengerCapacity)
            throw new OverloadException(
                    String.format("Cannot board %d passengers. Current: %d, Capacity: %d",
                            count, currentPassengers, passengerCapacity));

        currentPassengers += count;
    }

    // Disembarks passengers from the airplane
    @Override
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count < 0 || count > currentPassengers)
            throw new InvalidOperationException("Invalid passenger count for disembark");
        currentPassengers -= count;
    }

    // Returns the maximum passenger capacity
    @Override
    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    // Returns the current passenger count
    @Override
    public int getCurrentPassengers() {
        return currentPassengers;
    }

    // Loads cargo onto the airplane
    @Override
    public void loadCargo(double weight) throws OverloadException, InvalidOperationException {
        if (weight < 0) throw new InvalidOperationException("Cargo cannot be negative");
        if (currentCargo + weight > cargoCapacity)
            throw new OverloadException("Exceeds cargo capacity");
        currentCargo += weight;
    }

    // Unloads cargo from the airplane
    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight < 0 || weight > currentCargo)
            throw new InvalidOperationException("Invalid cargo weight");
        currentCargo -= weight;
    }

    // Returns the maximum cargo capacity
    @Override
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    // Returns the current cargo weight
    @Override
    public double getCurrentCargo() {
        return currentCargo;
    }

    // Schedules maintenance for the airplane
    @Override
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }

    // Checks if airplane requires maintenance
    @Override
    public boolean needsMaintenance() {
        return getCurrentMileage() > getMaintenanceInterval() || maintenanceNeeded;
    }

    // Performs maintenance and resets maintenance flag
    @Override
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

    // Estimates maximum flight range based on current fuel
    public double estimateRange() {
        return fuelLevel * calculateFuelEfficiency();
    }

    // Determines flight readiness status based on multiple factors
    public String getFlightReadinessStatus() {
        if (needsMaintenance()) return "Not Ready, Maintenance required";
        if (fuelLevel < 1000.0) return "Not Ready, Insufficient fuel";

        double utilization = (getOccupancyPercentage() + getCargoLoadPercentage()) / 2.0;

        if (utilization > 0.8) return "Ready, High utilization";
        if (utilization > 0.5) return "Ready, Standard utilization";
        return "Ready, Low utilization";
    }

    // Displays comprehensive airplane information
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Fuel: %.1f L, Passengers: %d/%d, Cargo: %.1f/%.1f kg, Range: %.0f km, Status: %s%n",
                fuelLevel, currentPassengers, passengerCapacity,
                currentCargo, cargoCapacity, estimateRange(),
                getFlightReadinessStatus());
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

    // Sets the current mileage for the airplane
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) throw new InvalidOperationException("Mileage cannot be negative");
        super.setCurrentMileage(mileage);
    }
}
