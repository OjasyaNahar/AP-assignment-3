package com.fleet.exceptions;

public class InsufficientFuelException extends Exception {

    public InsufficientFuelException(String message) {
        super(message);
    }

    public InsufficientFuelException(String message, Throwable cause) {
        super(message, cause);
    }
}
