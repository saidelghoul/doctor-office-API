package com.clinic.doctor_office.exception;

/**
 * Thrown by PatientService when no patient has the given id. Mapped to HTTP 404.
 */
public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(Long id) {
        super("Patient not found: " + id);
    }
}
