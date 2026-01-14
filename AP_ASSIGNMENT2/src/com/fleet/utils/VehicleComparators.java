package com.fleet.utils;

import com.fleet.vehicles.abstracts.Vehicle;
import java.util.Comparator;

public class VehicleComparators {

    // Compares vehicles by maximum speed in descending order (fastest first)
    public static final Comparator<Vehicle> BY_MAX_SPEED_DESC = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            return Double.compare(second.getMaxSpeed(), first.getMaxSpeed());
        }
    };

    // Compares vehicles by maximum speed in ascending order (slowest first)
    public static final Comparator<Vehicle> BY_MAX_SPEED_ASC = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            return Double.compare(first.getMaxSpeed(), second.getMaxSpeed());
        }
    };

    // Compares vehicles by fuel efficiency in descending order (most efficient first)
    public static final Comparator<Vehicle> BY_FUEL_EFFICIENCY_DESC = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            double efficiency1 = first.calculateFuelEfficiency();
            double efficiency2 = second.calculateFuelEfficiency();
            return Double.compare(efficiency2, efficiency1);
        }
    };

    // Compares vehicles by fuel efficiency in ascending order (least efficient first)
    public static final Comparator<Vehicle> BY_FUEL_EFFICIENCY_ASC = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            double efficiency1 = first.calculateFuelEfficiency();
            double efficiency2 = second.calculateFuelEfficiency();
            return Double.compare(efficiency1, efficiency2);
        }
    };

    // Compares vehicles by model name alphabetically (case-insensitive)
    public static final Comparator<Vehicle> BY_MODEL_NAME = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            String model1 = first.getModel();
            String model2 = second.getModel();
            return model1.compareToIgnoreCase(model2);
        }
    };

    // Compares vehicles by ID alphabetically (case-insensitive)
    public static final Comparator<Vehicle> BY_ID = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            String id1 = first.getId();
            String id2 = second.getId();
            return id1.compareToIgnoreCase(id2);
        }
    };

    // Compares vehicles by mileage in descending order (highest first)
    public static final Comparator<Vehicle> BY_MILEAGE_DESC = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            return Double.compare(second.getCurrentMileage(), first.getCurrentMileage());
        }
    };

    // Compares vehicles by mileage in ascending order (lowest first)
    public static final Comparator<Vehicle> BY_MILEAGE_ASC = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            return Double.compare(first.getCurrentMileage(), second.getCurrentMileage());
        }
    };

    // Compares vehicles by type name alphabetically (case-insensitive)
    public static final Comparator<Vehicle> BY_TYPE = new Comparator<Vehicle>() {
        @Override
        public int compare(Vehicle first, Vehicle second) {
            String type1 = first.getClass().getSimpleName();
            String type2 = second.getClass().getSimpleName();
            return type1.compareToIgnoreCase(type2);
        }
    };

    // Returns a human-readable description of the given comparator
    public static String getComparatorDescription(Comparator<Vehicle> comparator) {
        if (comparator == BY_MAX_SPEED_DESC) {
            return "Max Speed (Fastest First)";
        }
        if (comparator == BY_MAX_SPEED_ASC) {
            return "Max Speed (Slowest First)";
        }
        if (comparator == BY_FUEL_EFFICIENCY_DESC) {
            return "Fuel Efficiency (Best First)";
        }
        if (comparator == BY_FUEL_EFFICIENCY_ASC) {
            return "Fuel Efficiency (Worst First)";
        }
        if (comparator == BY_MODEL_NAME) {
            return "Model Name (A-Z)";
        }
        if (comparator == BY_ID) {
            return "Vehicle ID (A-Z)";
        }
        if (comparator == BY_MILEAGE_DESC) {
            return "Mileage (Highest First)";
        }
        if (comparator == BY_MILEAGE_ASC) {
            return "Mileage (Lowest First)";
        }
        if (comparator == BY_TYPE) {
            return "Vehicle Type (A-Z)";
        }
        return "Unknown Comparator";
    }

    // Private constructor to prevent instantiation of utility class
    private VehicleComparators() {
        throw new AssertionError("Utility class - do not instantiate");
    }
}
