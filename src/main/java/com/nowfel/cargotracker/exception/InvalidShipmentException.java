package com.nowfel.cargotracker.exception;

/** Thrown when a request is well-formed but breaks a business rule. */
public class InvalidShipmentException extends RuntimeException {
    public InvalidShipmentException(String message) {
        super(message);
    }
}
