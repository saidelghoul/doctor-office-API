package com.clinic.doctor_office.dto;

import com.clinic.doctor_office.domain.Patient;

import java.time.LocalDate;

/**
 * Short view used in search result lists.
 */
public record PatientSummaryResponse(Long id, String firstName, String lastName, LocalDate dateOfBirth,
                                     String phone, boolean archived) {

    public static PatientSummaryResponse from(Patient p) {
        return new PatientSummaryResponse(p.getId(), p.getFirstName(), p.getLastName(), p.getDateOfBirth(),
                p.getPhone(), p.isArchived());
    }
}