package com.fleet.vehicles.abstracts;

import com.fleet.exceptions.InvalidOperationException;

public abstract class LandVehicle extends Vehicle {

    private int numWheels;

    // Constructor initializes land vehicle with wheel count validation
    public LandVehicle(String id, String model, double maxSpeed, int numWheels)
            throws InvalidOperationException {
        super(id, model, maxSpeed);
        checkWheels(numWheels);
        this.numWheels = numWheels;
    }

    // Validates wheel count is within realistic operational range
    private void checkWheels(int wheels) throws InvalidOperationException {
        if (wheels < 2) throw new InvalidOperationException("At least 2 wheels required");
        if (wheels > 20) throw new InvalidOperationException("Unrealistic wheel count: " + wheels);
    }

    // Returns the number of wheels on the vehicle
    public int getNumWheels() {
        return numWheels;
    }

    // Calculates journey time including traffic delay factor
    public double estimateJourneyTime(double distance) {
        if (distance <= 0) return 0.0;
        return (distance / maxSpeed) * 1.1;
    }

    // Computes additional time due to traffic conditions
    public double calculateTrafficDelay(double distance) {
        if (distance <= 0) return 0.0;
        return (distance / maxSpeed) * 0.1;
    }

    // Estimates fuel consumption for road travel
    public double estimateRoadFuelConsumption(double distance) {
        double efficiency = calculateFuelEfficiency();
        if (efficiency <= 0) return 0.0;
        return distance / (efficiency * 0.95);
    }

    // Determines if vehicle meets highway operation requirements
    public boolean isHighwayCapable() {
        return maxSpeed >= 80 && numWheels >= 4;
    }

    // Calculates weight distribution per wheel
    public double calculateGroundPressurePerWheel(double weight) {
        if (numWheels == 0) return 0.0;
        return weight / numWheels;
    }

    // Returns vehicle category based on wheel configuration
    public String getVehicleCategory() {
        if (numWheels == 2) return "Two-Wheeler";
        if (numWheels == 3) return "Three-Wheeler";
        if (numWheels == 4) return "Four-Wheeler";
        if (numWheels == 6) return "Six-Wheeler";
        if (numWheels == 8) return "Eight-Wheeler";
        return numWheels + "-Wheeler";
    }

    // Displays land vehicle information with wheel specifications
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Type: Land Vehicle, Wheels: %d, Category: %s, Highway: %s%n",
                numWheels, getVehicleCategory(), isHighwayCapable() ? "Yes" : "No");
    }

    // Returns comprehensive land vehicle details as formatted string
    public String getDetailedLandInfo() {
        return String.format("%s, Wheels: %d, Traffic Delay: 10 percent, Highway: %s",
                getDetailedInfo(), numWheels, isHighwayCapable() ? "Yes" : "No");
    }
}
