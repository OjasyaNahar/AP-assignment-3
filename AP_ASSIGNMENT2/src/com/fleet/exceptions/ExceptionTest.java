package com.fleet.exceptions;

/**
 * Simple test class to verify that custom exceptions work correctly.
 * This is just for testing - delete this file after verification.
 */
public class ExceptionTest {
    public static void main(String[] args) {
        System.out.println("Testing Custom Exceptions...\n");

        // Test OverloadException
        try {
            throw new OverloadException("Test overload with 150kg when capacity is 100kg");
        } catch (OverloadException e) {
            System.out.println("✓ OverloadException caught: " + e.getMessage());
        }

        // Test InvalidOperationException
        try {
            throw new InvalidOperationException("Test invalid operation: negative distance");
        } catch (InvalidOperationException e) {
            System.out.println("✓ InvalidOperationException caught: " + e.getMessage());
        }

        // Test InsufficientFuelException with fuel details
        try {
            throw new InsufficientFuelException("Test fuel shortage - Need: 50.0 L, Have: 30.0 L, Shortage: 20.0 L");
        } catch (InsufficientFuelException e) {
            System.out.println("✓ InsufficientFuelException caught: " + e.getMessage());
        }

        System.out.println("\nAll exception classes working correctly!");
    }
}
