package com.bupa.careflow.core.common;

/** Thrown when a requested record does not exist. The API answers 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
