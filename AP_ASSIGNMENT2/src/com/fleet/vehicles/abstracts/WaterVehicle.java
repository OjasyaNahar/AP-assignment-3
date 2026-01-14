package com.fleet.vehicles.abstracts;

import com.fleet.exceptions.InvalidOperationException;

public abstract class WaterVehicle extends Vehicle {

    private boolean hasSail;

    // Constructor initializes water vehicle with sail capability
    public WaterVehicle(String id, String model, double maxSpeed, boolean hasSail)
            throws InvalidOperationException {
        super(id, model, maxSpeed);
        this.hasSail = hasSail;
    }

    // Returns whether the vehicle has sail capability
    public boolean hasSail() {
        return hasSail;
    }

    // Sets the sail capability for the vehicle
    public void setSailCapability(boolean hasSail) {
        this.hasSail = hasSail;
    }

    // Calculates journey time including water condition delays
    public double estimateJourneyTime(double distance) {
        if (distance <= 0) return 0.0;
        return (distance / maxSpeed) * 1.15;
    }

    // Computes additional time due to water conditions
    public double calculateWaterConditionDelay(double distance) {
        if (distance <= 0) return 0.0;
        return (distance / maxSpeed) * 0.15;
    }

    // Estimates fuel consumption adjusted for wind and water resistance
    public double estimateWaterFuelConsumption(double distance, double windCondition) {
        double efficiency = calculateFuelEfficiency();
        if (efficiency <= 0) return 0.0;

        double fuelFactor = 1.0;
        if (hasSail && windCondition > 0.3) {
            fuelFactor = 1.0 - (windCondition * 0.4);
        }

        double resistance = 1.05;
        double adjustedEfficiency = efficiency * fuelFactor / resistance;

        return distance / Math.max(adjustedEfficiency, 0.1);
    }

    // Converts speed from knots to kilometers per hour
    public static double knotsToKmh(double knots) {
        return knots * 1.852;
    }

    // Displays water vehicle information with sail specifications
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Type: Water Vehicle, Sail: %s, Condition Delay: 15 percent%n",
                hasSail ? "Yes" : "No");
    }

    // Returns comprehensive water vehicle details as formatted string
    public String getDetailedWaterInfo() {
        return String.format("%s, Sail: %s, Condition Delay: 15 percent",
                getDetailedInfo(), hasSail ? "Yes" : "No");
    }
}
