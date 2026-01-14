package com.fleet.vehicles.abstracts;

import com.fleet.exceptions.InvalidOperationException;
import com.fleet.exceptions.InsufficientFuelException;

public abstract class Vehicle implements Comparable<Vehicle> {

    private String id;
    private String model;
    private double currentMileage;
    protected double maxSpeed;

    // Constructor initializes vehicle with validated id and speed
    public Vehicle(String id, String model, double maxSpeed) throws InvalidOperationException {
        checkId(id);
        checkMaxSpeed(maxSpeed);
        this.id = id;
        this.model = model;
        this.maxSpeed = maxSpeed;
        this.currentMileage = 0.0;
    }

    // Validates vehicle ID is not null or empty
    private void checkId(String id) throws InvalidOperationException {
        if (id == null || id.trim().isEmpty()) {
            throw new InvalidOperationException("Vehicle ID cannot be null or empty");
        }
    }

    // Validates maximum speed is positive and realistic
    private void checkMaxSpeed(double maxSpeed) throws InvalidOperationException {
        if (maxSpeed <= 0) {
            throw new InvalidOperationException("Maximum speed must be positive");
        }
        if (maxSpeed > 2000) {
            throw new InvalidOperationException("Unrealistic speed: " + maxSpeed + " km/h");
        }
    }

    // Returns the vehicle identification number
    public String getId() {
        return id;
    }

    // Returns the vehicle model name
    public String getModel() {
        return model;
    }

    // Returns the maximum speed capability
    public double getMaxSpeed() {
        return maxSpeed;
    }

    // Returns the total distance traveled
    public double getCurrentMileage() {
        return currentMileage;
    }

    // Increments mileage by traveled distance
    protected void updateMileage(double distance) throws InvalidOperationException {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative");
        this.currentMileage += distance;
    }

    // Sets the current mileage to specified value
    public void setCurrentMileage(double mileage) throws InvalidOperationException {
        if (mileage < 0) throw new InvalidOperationException("Mileage cannot be negative");
        this.currentMileage = mileage;
    }

    // Abstract method for vehicle movement implementation
    public abstract void move(double distance) throws InvalidOperationException, InsufficientFuelException;

    // Abstract method for calculating fuel efficiency
    public abstract double calculateFuelEfficiency();

    // Abstract method for estimating journey time
    public abstract double estimateJourneyTime(double distance);

    // Displays vehicle information in formatted output
    public void displayInfo() {
        System.out.printf("ID: %s, Model: %s, Max Speed: %.1f km/h, Mileage: %.1f km%n",
                id, model, maxSpeed, currentMileage);
    }

    // Returns comprehensive vehicle details as formatted string
    public String getDetailedInfo() {
        return String.format("Vehicle ID %s, Model %s, MaxSpeed %.1f km/h, Mileage %.1f km, Efficiency %.1f km/l",
                id, model, maxSpeed, currentMileage, calculateFuelEfficiency());
    }

    // Determines if vehicle requires maintenance based on mileage
    public boolean needsBasicMaintenance() {
        return currentMileage > 10000.0;
    }

    // Calculates total fuel cost for given distance
    public double estimateFuelCost(double distance, double fuelPricePerLiter) {
        double efficiency = calculateFuelEfficiency();
        if (efficiency <= 0) return 0.0;
        return (distance / efficiency) * fuelPricePerLiter;
    }

    // Compares vehicles by fuel efficiency in descending order
    @Override
    public int compareTo(Vehicle other) {
        return Double.compare(other.calculateFuelEfficiency(), this.calculateFuelEfficiency());
    }

    // Checks equality based on vehicle ID
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vehicle v = (Vehicle) obj;
        return id.equals(v.id);
    }

    // Generates hash code based on vehicle ID
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    // Returns string representation of vehicle
    @Override
    public String toString() {
        return String.format("%s ID %s, Model %s", this.getClass().getSimpleName(), id, model);
    }
}
