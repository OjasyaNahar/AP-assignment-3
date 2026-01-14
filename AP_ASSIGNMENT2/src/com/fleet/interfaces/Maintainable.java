package com.fleet.interfaces;

public interface Maintainable {

    void scheduleMaintenance();

    boolean needsMaintenance();

    void performMaintenance();

    default double getMaintenanceInterval() {
        return 10000.0;
    }

    default double getKilometersUntilMaintenance(double currentMileage) {
        double nextMaintenanceMileage = Math.ceil(currentMileage / getMaintenanceInterval()) * getMaintenanceInterval();
        double remaining = nextMaintenanceMileage - currentMileage;
        return Math.max(0, remaining);
    }

    default boolean isMaintenanceOverdue(double currentMileage) {
        return currentMileage > getMaintenanceInterval() && needsMaintenance();
    }

    default String getMaintenancePriority(double currentMileage) {
        if (!needsMaintenance()) {
            return "NONE";
        }
        double overdueMileage = currentMileage - getMaintenanceInterval();
        if (overdueMileage <= 0) {
            return "LOW";
        } else if (overdueMileage <= 2000) {
            return "MEDIUM";
        } else if (overdueMileage <= 5000) {
            return "HIGH";
        } else {
            return "CRITICAL";
        }
    }

    default String getMaintenanceStatus(String vehicleId, double currentMileage) {
        String priority = getMaintenancePriority(currentMileage);
        double remaining = getKilometersUntilMaintenance(currentMileage);
        if (priority.equals("NONE")) {
            return String.format("Vehicle %s: Maintenance in %.0f km", vehicleId, remaining);
        } else {
            return String.format("Vehicle %s: Maintenance %s priority (overdue by %.0f km)",
                    vehicleId, priority, currentMileage - getMaintenanceInterval());
        }
    }
}
