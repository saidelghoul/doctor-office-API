package com.clinic.doctor_office.exception;

/**
 * Thrown when someone tries to modify an archived patient. Mapped to HTTP 409.
 */
public class PatientArchivedException extends RuntimeException {

    public PatientArchivedException(Long id) {
        super("Patient " + id + " is archived and cannot be modified");
    }
}