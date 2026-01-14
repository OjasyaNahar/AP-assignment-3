package com.fleet.simulation;

import com.fleet.interfaces.FuelConsumable;
import com.fleet.vehicles.abstracts.Vehicle;

public class VehicleSimulator implements Runnable {
    private Vehicle vehicle;
    private HighwayCounter counter;
    private volatile boolean running;
    private volatile boolean paused;
    private double distancePerUpdate;   // should be 1.0
    private long updateIntervalMs;      // should be 1000

    public VehicleSimulator(Vehicle vehicle, HighwayCounter counter,
                            double distancePerUpdate, long updateIntervalMs) {
        this.vehicle = vehicle;
        this.counter = counter;
        this.distancePerUpdate = distancePerUpdate;
        this.updateIntervalMs = updateIntervalMs;
        this.running = true;
        this.paused = false;
    }

    @Override
    public void run() {
        while (running) {
            if (!paused) {
                try {
                    if (vehicle instanceof FuelConsumable) {
                        FuelConsumable fuelVehicle = (FuelConsumable) vehicle;
                        if (fuelVehicle.getFuelLevel() > 0) {
                            // 1 km per second
                            vehicle.move(distancePerUpdate);     // mileage + fuel decrease

                            // Increment shared highway distance (tries to add 1 km)
                            counter.incrementOneSecond();
                        } else {
                            // Out of fuel → pause until Refuel pressed in GUI
                            paused = true;
                        }
                    } else {
                        // Non-fuel vehicles still contribute to distance
                        vehicle.move(distancePerUpdate);
                        counter.incrementOneSecond();
                    }
                } catch (Exception e) {
                    System.err.println("Error moving vehicle " + vehicle.getId() + ": " + e.getMessage());
                }
            }

            try {
                Thread.sleep(updateIntervalMs);          // ~1 update per second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop() {
        running = false;
    }

    public void restart() {
        running = true;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isPaused() {
        return paused;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void refuelVehicle(double amount) {
        if (vehicle instanceof FuelConsumable) {
            try {
                ((FuelConsumable) vehicle).refuel(amount);
                if (paused && ((FuelConsumable) vehicle).getFuelLevel() > 0) {
                    resume();
                }
            } catch (Exception e) {
                System.err.println("Error refueling vehicle " + vehicle.getId() + ": " + e.getMessage());
            }
        }
    }
}
