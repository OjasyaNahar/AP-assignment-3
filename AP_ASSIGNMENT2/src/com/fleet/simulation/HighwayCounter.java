package com.fleet.simulation;

public class HighwayCounter {
    private double totalKilometers;
    private boolean useSynchronization;

    public HighwayCounter(boolean useSynchronization) {
        this.totalKilometers = 0.0;
        this.useSynchronization = useSynchronization;
    }

    /*
      Called ONCE per vehicle per second.
      Logically should add 1.0 km to the shared total.
      Implemented as 100 * 0.01 km steps so that, without sync,
      overlapping read/modify/write operations lose some increments.
     */
    public void incrementOneSecond() {
        if (useSynchronization) {
            // Correct, thread-safe: protect the whole 1 km addition
            synchronized (this) {
                for (int i = 0; i < 100; i++) {
                    totalKilometers += 0.01;   // 100 * 0.01 = 1.0 km
                }
            }
        } else {
            // Unsynchronized: many R/M/W cycles on shared state,
            // so some 0.01 steps get overwritten when threads interleave.
            for (int i = 0; i < 100; i++) {
                double current = totalKilometers;  // read
                current += 0.01;                   // modify
                totalKilometers = current;         // write (race-prone)
            }
        }
    }

    public double getTotalKilometers() {
        return totalKilometers;
    }

    public void reset() {
        if (useSynchronization) {
            synchronized (this) {
                totalKilometers = 0.0;
            }
        } else {
            totalKilometers = 0.0;
        }
    }

    public boolean isUsingSynchronization() {
        return useSynchronization;
    }

    public void setUseSynchronization(boolean useSynchronization) {
        this.useSynchronization = useSynchronization;
    }
}
