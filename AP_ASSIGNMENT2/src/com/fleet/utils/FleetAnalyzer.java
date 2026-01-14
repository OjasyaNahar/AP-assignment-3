package com.fleet.utils;

import com.fleet.vehicles.abstracts.Vehicle;
import java.util.*;

public class FleetAnalyzer {

    // Finds the vehicle with the highest maximum speed in the fleet
    public static Vehicle findFastestVehicle(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return null;
        }
        return Collections.max(fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }

    // Finds the vehicle with the lowest maximum speed in the fleet
    public static Vehicle findSlowestVehicle(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return null;
        }
        return Collections.min(fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }

    // Finds the vehicle with the best fuel efficiency in the fleet
    public static Vehicle findMostEfficientVehicle(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return null;
        }
        return Collections.max(fleet, Comparator.comparingDouble(Vehicle::calculateFuelEfficiency));
    }

    // Finds the vehicle with the worst fuel efficiency in the fleet
    public static Vehicle findLeastEfficientVehicle(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return null;
        }
        return Collections.min(fleet, Comparator.comparingDouble(Vehicle::calculateFuelEfficiency));
    }

    // Finds the vehicle with the highest accumulated mileage in the fleet
    public static Vehicle findHighestMileageVehicle(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return null;
        }
        return Collections.max(fleet, Comparator.comparingDouble(Vehicle::getCurrentMileage));
    }

    // Finds the vehicle with the lowest accumulated mileage in the fleet
    public static Vehicle findLowestMileageVehicle(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return null;
        }
        return Collections.min(fleet, Comparator.comparingDouble(Vehicle::getCurrentMileage));
    }

    // Returns a sorted set of all unique vehicle model names in the fleet
    public static Set<String> getDistinctModels(List<Vehicle> fleet) {
        Set<String> modelSet = new TreeSet<>();

        if (fleet == null || fleet.isEmpty()) {
            return modelSet;
        }

        for (Vehicle vehicle : fleet) {
            modelSet.add(vehicle.getModel());
        }

        return modelSet;
    }

    // Returns a sorted set of all unique vehicle type names in the fleet
    public static Set<String> getDistinctTypes(List<Vehicle> fleet) {
        Set<String> typeSet = new TreeSet<>();

        if (fleet == null || fleet.isEmpty()) {
            return typeSet;
        }

        for (Vehicle vehicle : fleet) {
            String typeName = vehicle.getClass().getSimpleName();
            typeSet.add(typeName);
        }

        return typeSet;
    }

    // Calculates the average maximum speed across all vehicles in the fleet
    public static double calculateAverageMaxSpeed(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return 0.0;
        }

        double totalSpeed = 0.0;

        for (Vehicle vehicle : fleet) {
            totalSpeed += vehicle.getMaxSpeed();
        }

        return totalSpeed / fleet.size();
    }

    // Calculates the average fuel efficiency across all vehicles in the fleet
    public static double calculateAverageFuelEfficiency(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return 0.0;
        }

        double totalEfficiency = 0.0;
        int count = 0;

        for (Vehicle vehicle : fleet) {
            double efficiency = vehicle.calculateFuelEfficiency();

            if (efficiency > 0) {
                totalEfficiency += efficiency;
                count++;
            }
        }

        return count > 0 ? totalEfficiency / count : 0.0;
    }

    // Calculates the total combined mileage of all vehicles in the fleet
    public static double calculateTotalMileage(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return 0.0;
        }

        double totalMileage = 0.0;

        for (Vehicle vehicle : fleet) {
            totalMileage += vehicle.getCurrentMileage();
        }

        return totalMileage;
    }

    // Groups vehicles by their type and returns a map of type names to vehicle lists
    public static Map<String, List<Vehicle>> groupByType(List<Vehicle> fleet) {
        Map<String, List<Vehicle>> groupedVehicles = new TreeMap<>();

        if (fleet == null || fleet.isEmpty()) {
            return groupedVehicles;
        }

        for (Vehicle vehicle : fleet) {
            String typeName = vehicle.getClass().getSimpleName();

            groupedVehicles.putIfAbsent(typeName, new ArrayList<>());
            groupedVehicles.get(typeName).add(vehicle);
        }

        return groupedVehicles;
    }

    // Generates a comprehensive analysis report for the entire fleet
    public static String generateAnalysisReport(List<Vehicle> fleet) {
        if (fleet == null || fleet.isEmpty()) {
            return "No vehicles in fleet to analyze.";
        }

        StringBuilder report = new StringBuilder();

        report.append("\nFLEET ANALYSIS REPORT\n\n");

        appendBasicStatistics(report, fleet);
        appendSpeedAnalysis(report, fleet);
        appendEfficiencyAnalysis(report, fleet);
        appendMileageAnalysis(report, fleet);
        appendDistinctModels(report, fleet);

        return report.toString();
    }

    // Appends basic statistics section to the report
    private static void appendBasicStatistics(StringBuilder report, List<Vehicle> fleet) {
        report.append("BASIC STATISTICS\n");
        report.append(String.format(" Total Vehicles: %d\n", fleet.size()));
        report.append(String.format(" Distinct Models: %d\n", getDistinctModels(fleet).size()));
        report.append(String.format(" Distinct Types: %d\n", getDistinctTypes(fleet).size()));
        report.append(String.format(" Total Fleet Mileage: %.1f km\n", calculateTotalMileage(fleet)));
        report.append(String.format(" Average Max Speed: %.1f km/h\n", calculateAverageMaxSpeed(fleet)));
        report.append(String.format(" Average Fuel Efficiency: %.2f km/L\n\n", calculateAverageFuelEfficiency(fleet)));
    }

    // Appends speed analysis section to the report
    private static void appendSpeedAnalysis(StringBuilder report, List<Vehicle> fleet) {
        Vehicle fastest = findFastestVehicle(fleet);
        Vehicle slowest = findSlowestVehicle(fleet);

        report.append("SPEED ANALYSIS\n");

        if (fastest != null) {
            report.append(String.format(" Fastest: %s (%s) at %.1f km/h\n",
                    fastest.getId(), fastest.getClass().getSimpleName(), fastest.getMaxSpeed()));
        }

        if (slowest != null) {
            report.append(String.format(" Slowest: %s (%s) at %.1f km/h\n\n",
                    slowest.getId(), slowest.getClass().getSimpleName(), slowest.getMaxSpeed()));
        }
    }

    // Appends efficiency analysis section to the report
    private static void appendEfficiencyAnalysis(StringBuilder report, List<Vehicle> fleet) {
        Vehicle mostEfficient = findMostEfficientVehicle(fleet);
        Vehicle leastEfficient = findLeastEfficientVehicle(fleet);

        report.append("EFFICIENCY ANALYSIS\n");

        if (mostEfficient != null) {
            report.append(String.format(" Most Efficient: %s (%s) at %.2f km/L\n",
                    mostEfficient.getId(), mostEfficient.getClass().getSimpleName(),
                    mostEfficient.calculateFuelEfficiency()));
        }

        if (leastEfficient != null) {
            report.append(String.format(" Least Efficient: %s (%s) at %.2f km/L\n\n",
                    leastEfficient.getId(), leastEfficient.getClass().getSimpleName(),
                    leastEfficient.calculateFuelEfficiency()));
        }
    }

    // Appends mileage analysis section to the report
    private static void appendMileageAnalysis(StringBuilder report, List<Vehicle> fleet) {
        Vehicle highestMileage = findHighestMileageVehicle(fleet);
        Vehicle lowestMileage = findLowestMileageVehicle(fleet);

        report.append("MILEAGE ANALYSIS\n");

        if (highestMileage != null) {
            report.append(String.format(" Highest: %s (%s) with %.1f km\n",
                    highestMileage.getId(), highestMileage.getClass().getSimpleName(),
                    highestMileage.getCurrentMileage()));
        }

        if (lowestMileage != null) {
            report.append(String.format(" Lowest: %s (%s) with %.1f km\n\n",
                    lowestMileage.getId(), lowestMileage.getClass().getSimpleName(),
                    lowestMileage.getCurrentMileage()));
        }
    }

    // Appends distinct models section to the report
    private static void appendDistinctModels(StringBuilder report, List<Vehicle> fleet) {
        report.append("DISTINCT MODELS (Alphabetical)\n");

        Set<String> models = getDistinctModels(fleet);

        for (String model : models) {
            report.append(String.format(" %s\n", model));
        }

        report.append("\n");
    }

    // Private constructor to prevent instantiation of utility class
    private FleetAnalyzer() {
        throw new AssertionError("Utility class - do not instantiate");
    }
}
