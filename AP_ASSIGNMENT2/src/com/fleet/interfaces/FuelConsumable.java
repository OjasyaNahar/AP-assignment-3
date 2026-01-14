package com.fleet.interfaces;

import com.fleet.exceptions.InvalidOperationException;
import com.fleet.exceptions.InsufficientFuelException;

public interface FuelConsumable {

    void refuel(double amount) throws InvalidOperationException;

    double getFuelLevel();

    double consumeFuel(double distance) throws InsufficientFuelException;

    default double estimateFuelConsumption(double distance) {
        return distance / 10.0;
    }

    default boolean hasEnoughFuel(double distance) {
        return getFuelLevel() >= estimateFuelConsumption(distance);
    }
}
