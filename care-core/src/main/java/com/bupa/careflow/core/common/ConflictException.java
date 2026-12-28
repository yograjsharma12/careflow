package com.bupa.careflow.core.common;

/** Thrown when a request is valid but does not fit the current state. The API answers 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
