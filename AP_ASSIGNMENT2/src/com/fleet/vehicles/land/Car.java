package com.fleet.vehicles.land;

import com.fleet.exceptions.*;
import com.fleet.interfaces.*;
import com.fleet.vehicles.abstracts.LandVehicle;

public class Car extends LandVehicle implements FuelConsumable, PassengerCarrier, Maintainable {

    private double fuelLevel;
    private final int passengerCapacity;
    private int currentPassengers;
    private boolean maintenanceNeeded;

    private static final double DEFAULT_MAX_SPEED = 120.0;
    private static final int DEFAULT_WHEELS = 4;
    private static final int DEFAULT_PASSENGER_CAPACITY = 5;
    private static final double FUEL_EFFICIENCY = 15.0;

    // Constructor initializes car with default specifications
    public Car(String id, String model) throws InvalidOperationException {
        super(id, model, DEFAULT_MAX_SPEED, DEFAULT_WHEELS);
        this.fuelLevel = 0;
        this.passengerCapacity = DEFAULT_PASSENGER_CAPACITY;
        this.currentPassengers = 0;
        this.maintenanceNeeded = false;
    }

    // Constructor initializes car with custom specifications
    public Car(String id, String model, double maxSpeed, int passengerCapacity) throws InvalidOperationException {
        super(id, model, maxSpeed, DEFAULT_WHEELS);

        if (passengerCapacity < 1 || passengerCapacity > 8)
            throw new InvalidOperationException("Passenger capacity must be 1-8");

        this.fuelLevel = 0;
        this.passengerCapacity = passengerCapacity;
        this.currentPassengers = 0;
        this.maintenanceNeeded = false;
    }

    // Moves car by consuming fuel and updating mileage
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

        System.out.printf("Car %s driving %.1f km with %d passengers%n", getId(), distance, currentPassengers);

        if (needsMaintenance()) scheduleMaintenance();
    }

    // Calculates fuel efficiency adjusted for passenger load
    public double calculateFuelEfficiency() {
        double factor = 1.0 - (currentPassengers * 0.02);
        return FUEL_EFFICIENCY * factor;
    }

    // Adds fuel to the car tank
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) throw new InvalidOperationException("Fuel must be positive");
        fuelLevel += amount;
        System.out.printf("Car %s refueled %.1f L, total %.1f L%n", getId(), amount, fuelLevel);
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

    // Boards passengers onto the car
    public void boardPassengers(int count) throws OverloadException, InvalidOperationException {
        if (count < 0) throw new InvalidOperationException("Passenger count cannot be negative");
        if (count == 0) return;

        if (currentPassengers + count > passengerCapacity)
            throw new OverloadException("Cannot board that many passengers");

        currentPassengers += count;
    }

    // Disembarks passengers from the car
    public void disembarkPassengers(int count) throws InvalidOperationException {
        if (count < 0 || count > currentPassengers)
            throw new InvalidOperationException("Invalid passenger count to disembark");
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

    // Schedules maintenance for the car
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }

    // Checks if car requires maintenance
    public boolean needsMaintenance() {
        return getCurrentMileage() > getMaintenanceInterval() || maintenanceNeeded;
    }

    // Performs maintenance and resets maintenance flag
    public void performMaintenance() {
        maintenanceNeeded = false;
    }

    // Calculates total weight including passengers
    public double calculateTotalWeight(double carWeight) {
        return carWeight + currentPassengers * 70.0;
    }

    // Estimates maximum travel range based on current fuel
    public double estimateRange() {
        return fuelLevel * calculateFuelEfficiency();
    }

    // Checks if car can complete round trip with current fuel
    public boolean canCompleteRoundTrip(double distance) {
        return hasEnoughFuel(distance * 2);
    }

    // Calculates passenger occupancy as percentage
    public double getOccupancyPercentage() {
        return passengerCapacity == 0 ? 0.0 : (double) currentPassengers / passengerCapacity;
    }

    // Returns comprehensive car status report as formatted string
    public String getCarStatus() {
        return String.format(
                "Car Report%nID: %s, Model: %s%nFuel: %.1f L, Range: %.0f km%nPassengers: %d/%d, Occupancy: %.0f percent%nMileage: %.1f km, Maintenance: %s%nEfficiency: %.1f km/L, Max Speed: %.0f km/h",
                getId(), getModel(),
                fuelLevel, estimateRange(),
                currentPassengers, passengerCapacity, getOccupancyPercentage() * 100,
                getCurrentMileage(), needsMaintenance() ? "Needed" : "OK",
                calculateFuelEfficiency(), getMaxSpeed()
        );
    }

    // Displays comprehensive car information
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Fuel: %.1f L, Passengers: %d/%d, Range: %.0f km, Maintenance: %s%n",
                fuelLevel, currentPassengers, passengerCapacity,
                estimateRange(), needsMaintenance() ? "Needed" : "OK");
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

    // Sets the current mileage for the car
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) throw new InvalidOperationException("Mileage cannot be negative");
        super.setCurrentMileage(mileage);
    }
}
