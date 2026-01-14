package com.fleet.simulation;

import com.fleet.vehicles.abstracts.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class SimulationController {
    private List<VehicleSimulator> simulators;
    private List<Thread> threads;
    private HighwayCounter counter;

    public SimulationController(HighwayCounter counter) {
        this.simulators = new ArrayList<>();
        this.threads = new ArrayList<>();
        this.counter = counter;
    }

    public void addVehicle(Vehicle vehicle, double distancePerUpdate, long updateIntervalMs) {
        VehicleSimulator simulator = new VehicleSimulator(vehicle, counter, distancePerUpdate, updateIntervalMs);
        simulators.add(simulator);
    }

    public void startSimulation() {
        threads.clear();
        for (VehicleSimulator simulator : simulators) {
            simulator.restart();
            Thread t = new Thread(simulator);
            threads.add(t);
            t.start();
        }
    }

    public void stopSimulation() {
        for (VehicleSimulator simulator : simulators) {
            simulator.stop();
        }
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        threads.clear();
    }

    public List<VehicleSimulator> getSimulators() {
        return simulators;
    }
}
