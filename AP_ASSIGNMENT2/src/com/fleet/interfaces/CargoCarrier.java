package com.fleet.interfaces;

import com.fleet.exceptions.OverloadException;
import com.fleet.exceptions.InvalidOperationException;

public interface CargoCarrier {

    void loadCargo(double weight) throws OverloadException, InvalidOperationException;

    void unloadCargo(double weight) throws InvalidOperationException;

    double getCargoCapacity();

    double getCurrentCargo();

    default double getRemainingCargoCapacity() {
        return getCargoCapacity() - getCurrentCargo();
    }

    default boolean canLoadCargo(double weight) {
        return weight >= 0 && (getCurrentCargo() + weight) <= getCargoCapacity();
    }

    default double getCargoLoadPercentage() {
        if (getCargoCapacity() == 0) return 0.0;
        return getCurrentCargo() / getCargoCapacity();
    }

    default boolean isHeavilyLoaded() {
        return getCargoLoadPercentage() > 0.5;
    }
}
