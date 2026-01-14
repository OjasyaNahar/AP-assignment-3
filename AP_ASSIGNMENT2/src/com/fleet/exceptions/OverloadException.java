package com.fleet.exceptions;

public class OverloadException extends Exception {

    public OverloadException(String message) {
        super(message);
    }

    public OverloadException(String message, Throwable cause) {
        super(message, cause);
    }
}
