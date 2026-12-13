package com.clinic.doctor_office.dto;

import com.clinic.doctor_office.domain.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Input for registering and updating a patient. The client never sends id or archived.
 */
public record PatientRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotNull Gender gender,
        @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "must be a valid phone number") String phone,
        @Email @Size(max = 150) String email,
        @Pattern(regexp = "^\\d{8}$", message = "must be exactly 8 digits") String nationalId,
        @Size(max = 255) String address) {
}