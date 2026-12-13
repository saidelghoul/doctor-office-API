package com.clinic.doctor_office.service;

import com.clinic.doctor_office.domain.Patient;
import com.clinic.doctor_office.dto.PageResponse;
import com.clinic.doctor_office.dto.PatientRequest;
import com.clinic.doctor_office.dto.PatientResponse;
import com.clinic.doctor_office.dto.PatientSummaryResponse;
import com.clinic.doctor_office.exception.DuplicatePatientException;
import com.clinic.doctor_office.exception.PatientArchivedException;
import com.clinic.doctor_office.exception.PatientNotFoundException;
import com.clinic.doctor_office.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Patient use cases. Patient data is never cached.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PatientService {

    static final int MAX_PAGE_SIZE = 100;

    private final PatientRepository patientRepository;

    @Transactional
    public PatientResponse register(PatientRequest request) {
        String nationalId = blankToNull(request.nationalId());
        if (nationalId != null && patientRepository.existsByNationalId(nationalId)) {
            throw new DuplicatePatientException();
        }
        Patient patient = new Patient();
        apply(request, patient);
        return PatientResponse.from(patientRepository.save(patient));
    }

    @Transactional
    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = findOrThrow(id);
        if (patient.isArchived()) {
            throw new PatientArchivedException(id);
        }
        String nationalId = blankToNull(request.nationalId());
        if (nationalId != null && patientRepository.existsByNationalIdAndIdNot(nationalId, id)) {
            throw new DuplicatePatientException();
        }
        apply(request, patient);
        // No save(): the entity is managed, so Hibernate's dirty checking writes the change at commit.
        return PatientResponse.from(patient);
    }

    public PatientResponse getById(Long id) {
        return PatientResponse.from(findOrThrow(id));
    }

    public PageResponse<PatientSummaryResponse> search(String query, boolean includeArchived, int page, int size) {
        String normalizedQuery = query == null ? "" : query.trim();
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("lastName", "firstName"));
        Page<Patient> result = patientRepository.search(normalizedQuery, includeArchived, pageable);
        return PageResponse.from(result.map(PatientSummaryResponse::from));
    }

    /**
     * Archiving is a soft delete and is idempotent: archiving an archived patient is a no-op.
     */
    @Transactional
    public void archive(Long id) {
        findOrThrow(id).setArchived(true);
    }

    private Patient findOrThrow(Long id) {
        return patientRepository.findById(id).orElseThrow(() -> new PatientNotFoundException(id));
    }

    private static void apply(PatientRequest request, Patient patient) {
        patient.setFirstName(request.firstName().trim());
        patient.setLastName(request.lastName().trim());
        patient.setDateOfBirth(request.dateOfBirth());
        patient.setGender(request.gender());
        patient.setPhone(request.phone().trim());
        patient.setEmail(blankToNull(request.email()));
        patient.setNationalId(blankToNull(request.nationalId()));
        patient.setAddress(blankToNull(request.address()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}