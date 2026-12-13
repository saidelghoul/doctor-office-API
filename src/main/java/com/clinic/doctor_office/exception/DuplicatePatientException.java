package com.clinic.doctor_office.exception;

/**
 * Thrown when a national ID is already used by another patient. Mapped to HTTP 409.
 */
public class DuplicatePatientException extends RuntimeException {

    // The value is deliberately not echoed: national IDs are personal data.
    public DuplicatePatientException() {
        super("A patient with this national ID already exists");
    }
}