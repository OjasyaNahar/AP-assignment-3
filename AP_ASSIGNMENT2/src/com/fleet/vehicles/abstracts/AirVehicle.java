package com.fleet.vehicles.abstracts;

import com.fleet.exceptions.InvalidOperationException;

public abstract class AirVehicle extends Vehicle {

    private double maxAltitude;

    // Constructor initializes air vehicle with altitude validation
    public AirVehicle(String id, String model, double maxSpeed, double maxAltitude)
            throws InvalidOperationException {
        super(id, model, maxSpeed);
        validateMaxAltitude(maxAltitude);
        this.maxAltitude = maxAltitude;
    }

    // Validates altitude is within acceptable operational range
    private void validateMaxAltitude(double altitude) throws InvalidOperationException {
        if (altitude < 100) throw new InvalidOperationException("Min altitude: 100m");
        if (altitude > 20000) throw new InvalidOperationException("Max altitude seems unrealistic: " + altitude);
    }

    // Returns the maximum altitude capability
    public double getMaxAltitude() {
        return maxAltitude;
    }

    // Calculates journey time with air travel efficiency factor
    @Override
    public double estimateJourneyTime(double distance) {
        if (distance <= 0) return 0.0;
        return (distance / maxSpeed) * 0.95;
    }

    // Computes time saved by direct air path routing
    public double calculateDirectPathAdvantage(double distance) {
        if (distance <= 0) return 0.0;
        return (distance / maxSpeed) * 0.05;
    }

    // Estimates fuel consumption adjusted for cruising altitude
    public double estimateAltitudeFuelConsumption(double distance, double cruiseAltitude) {
        double baseEfficiency = calculateFuelEfficiency();
        if (baseEfficiency <= 0) return 0.0;

        double factor = 1.0;
        if (cruiseAltitude > 8000) {
            factor = 1.15;
        } else if (cruiseAltitude < 3000) {
            factor = 0.9;
        }

        return distance / (baseEfficiency * factor);
    }

    // Returns the most fuel-efficient cruising altitude
    public double getOptimalCruisingAltitude() {
        return maxAltitude * 0.75;
    }

    // Checks if vehicle can safely operate at given altitude
    public boolean canOperateAtAltitude(double altitude) {
        return altitude >= 0 && altitude <= maxAltitude;
    }

    // Calculates atmospheric density at specified altitude
    public double calculateAirDensity(double altitude) {
        return Math.exp(-altitude / 8400.0);
    }

    // Computes required takeoff distance based on weight and altitude
    public double estimateTakeoffDistance(double weight, double altitude) {
        double base = 1000.0;
        double weightFactor = weight / 50000.0;
        double altitudeFactor = 1.0 + (altitude / 10000.0);
        return base * weightFactor * altitudeFactor;
    }

    // Determines aircraft category based on altitude capability
    public String getAircraftCategory() {
        if (maxAltitude < 3000) return "Low-Altitude";
        if (maxAltitude < 8000) return "Medium-Altitude";
        if (maxAltitude < 15000) return "High-Altitude";
        return "Very High-Altitude";
    }

    // Evaluates if weather conditions meet safe flight requirements
    public boolean isWeatherSuitable(double visibility, double windSpeed, double ceiling) {
        return visibility >= 5.0 && windSpeed <= 50.0 && ceiling >= 300.0;
    }

    // Displays air vehicle information with altitude specifications
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("Type: Air Vehicle, Max Altitude: %.0f m, Category: %s, Optimal Cruise: %.0f m%n",
                maxAltitude, getAircraftCategory(), getOptimalCruisingAltitude());
    }

    // Returns comprehensive air vehicle details as formatted string
    public String getDetailedAirInfo() {
        return String.format("%s, Max Altitude: %.0fm, Direct Path Advantage: 5 percent, Category: %s",
                getDetailedInfo(), maxAltitude, getAircraftCategory());
    }
}
