package com.fleet.interfaces;

import com.fleet.exceptions.OverloadException;
import com.fleet.exceptions.InvalidOperationException;

public interface PassengerCarrier {

    void boardPassengers(int count) throws OverloadException, InvalidOperationException;

    void disembarkPassengers(int count) throws InvalidOperationException;

    int getPassengerCapacity();

    int getCurrentPassengers();

    default int getAvailableSeats() {
        return getPassengerCapacity() - getCurrentPassengers();
    }

    default boolean canBoardPassengers(int count) {
        return count >= 0 && (getCurrentPassengers() + count) <= getPassengerCapacity();
    }

    default double getOccupancyPercentage() {
        if (getPassengerCapacity() == 0) return 0.0;
        return (double) getCurrentPassengers() / getPassengerCapacity();
    }

    default boolean isAtFullCapacity() {
        return getCurrentPassengers() >= getPassengerCapacity();
    }

    default boolean isEmpty() {
        return getCurrentPassengers() == 0;
    }

    default int boardMaxPossiblePassengers(int requestedCount) throws InvalidOperationException {
        if (requestedCount < 0) {
            throw new InvalidOperationException("Passenger count cannot be negative");
        }
        int availableSeats = getAvailableSeats();
        int passengersToBoard = Math.min(requestedCount, availableSeats);
        if (passengersToBoard > 0) {
            try {
                boardPassengers(passengersToBoard);
            } catch (OverloadException e) {
                return 0;
            }
        }
        return passengersToBoard;
    }
}
