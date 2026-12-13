package com.clinic.doctor_office.dto;

import com.clinic.doctor_office.domain.Gender;
import com.clinic.doctor_office.domain.Patient;

import java.time.LocalDate;

/**
 * Full patient view. Never exposes the appointments collection.
 */
public record PatientResponse(Long id, String firstName, String lastName, LocalDate dateOfBirth, Gender gender,
                              String phone, String email, String nationalId, String address, boolean archived) {

    public static PatientResponse from(Patient p) {
        return new PatientResponse(p.getId(), p.getFirstName(), p.getLastName(), p.getDateOfBirth(),
                p.getGender(), p.getPhone(), p.getEmail(), p.getNationalId(), p.getAddress(), p.isArchived());
    }
}