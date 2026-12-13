package com.clinic.doctor_office.service;

import com.clinic.doctor_office.domain.Gender;
import com.clinic.doctor_office.domain.Patient;
import com.clinic.doctor_office.dto.PageResponse;
import com.clinic.doctor_office.dto.PatientRequest;
import com.clinic.doctor_office.dto.PatientResponse;
import com.clinic.doctor_office.dto.PatientSummaryResponse;
import com.clinic.doctor_office.exception.DuplicatePatientException;
import com.clinic.doctor_office.exception.PatientArchivedException;
import com.clinic.doctor_office.exception.PatientNotFoundException;
import com.clinic.doctor_office.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    // Untrimmed name, blank email and padded address on purpose: they check the normalisation.
    private static PatientRequest request(String nationalId) {
        return new PatientRequest("  Amine ", "Ben Salah", LocalDate.of(1990, 5, 17), Gender.MALE,
                "+216 22 123 456", "", nationalId, " Hammamet ");
    }

    private static Patient existing(long id, boolean archived) {
        return Patient.builder().id(id).firstName("Old").lastName("Name")
                .dateOfBirth(LocalDate.of(1980, 1, 1)).gender(Gender.FEMALE)
                .phone("11111111").archived(archived).build();
    }

    // ---- register ----

    @Test
    void register_savesNormalisedPatient() {
        when(patientRepository.existsByNationalId("12345678")).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> {
            Patient p = invocation.getArgument(0);
            p.setId(7L);
            return p;
        });

        PatientResponse response = patientService.register(request("12345678"));

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientRepository).save(captor.capture());
        Patient saved = captor.getValue();
        assertThat(saved.getFirstName()).isEqualTo("Amine");
        assertThat(saved.getEmail()).isNull();
        assertThat(saved.getAddress()).isEqualTo("Hammamet");
        assertThat(saved.isArchived()).isFalse();
        assertThat(response.id()).isEqualTo(7L);
    }

    @Test
    void register_rejectsDuplicateNationalId() {
        when(patientRepository.existsByNationalId("12345678")).thenReturn(true);

        assertThatThrownBy(() -> patientService.register(request("12345678")))
                .isInstanceOf(DuplicatePatientException.class);
        verify(patientRepository, never()).save(any());
    }

    @Test
    void register_withoutNationalId_skipsUniquenessCheck() {
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        patientService.register(request(null));

        verify(patientRepository, never()).existsByNationalId(anyString());
    }

    // ---- update ----

    @Test
    void update_changesFieldsOfExistingPatient() {
        Patient patient = existing(3L, false);
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient));
        when(patientRepository.existsByNationalIdAndIdNot("12345678", 3L)).thenReturn(false);

        PatientResponse response = patientService.update(3L, request("12345678"));

        assertThat(patient.getFirstName()).isEqualTo("Amine");
        assertThat(patient.getNationalId()).isEqualTo("12345678");
        assertThat(response.lastName()).isEqualTo("Ben Salah");
    }

    @Test
    void update_throwsWhenPatientMissing() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.update(99L, request(null)))
                .isInstanceOf(PatientNotFoundException.class);
    }

    @Test
    void update_rejectsArchivedPatient() {
        when(patientRepository.findById(3L)).thenReturn(Optional.of(existing(3L, true)));

        assertThatThrownBy(() -> patientService.update(3L, request("12345678")))
                .isInstanceOf(PatientArchivedException.class);
        verify(patientRepository, never()).existsByNationalIdAndIdNot(anyString(), anyLong());
    }

    @Test
    void update_rejectsNationalIdOfAnotherPatient() {
        when(patientRepository.findById(3L)).thenReturn(Optional.of(existing(3L, false)));
        when(patientRepository.existsByNationalIdAndIdNot("12345678", 3L)).thenReturn(true);

        assertThatThrownBy(() -> patientService.update(3L, request("12345678")))
                .isInstanceOf(DuplicatePatientException.class);
    }

    // ---- getById ----

    @Test
    void getById_returnsPatient() {
        when(patientRepository.findById(3L)).thenReturn(Optional.of(existing(3L, false)));

        assertThat(patientService.getById(3L).id()).isEqualTo(3L);
    }

    @Test
    void getById_throwsWhenMissing() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.getById(99L)).isInstanceOf(PatientNotFoundException.class);
    }

    // ---- archive ----

    @Test
    void archive_setsArchivedFlag() {
        Patient patient = existing(3L, false);
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient));

        patientService.archive(3L);

        assertThat(patient.isArchived()).isTrue();
    }

    @Test
    void archive_isIdempotent() {
        Patient patient = existing(3L, true);
        when(patientRepository.findById(3L)).thenReturn(Optional.of(patient));

        patientService.archive(3L);

        assertThat(patient.isArchived()).isTrue();
    }

    @Test
    void archive_throwsWhenMissing() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.archive(99L)).isInstanceOf(PatientNotFoundException.class);
    }

    // ---- search ----

    @Test
    void search_trimsQuery_sortsByName_andClampsPaging() {
        when(patientRepository.search(eq("john"), eq(false), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(existing(1L, false))));

        PageResponse<PatientSummaryResponse> result = patientService.search("  john ", false, -5, 1000);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(patientRepository).search(eq("john"), eq(false), captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(PatientService.MAX_PAGE_SIZE);
        assertThat(pageable.getSort()).isEqualTo(Sort.by("lastName", "firstName"));
        assertThat(result.content()).hasSize(1);
    }

    @Test
    void search_nullQueryBecomesEmptyString() {
        when(patientRepository.search(eq(""), eq(true), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<PatientSummaryResponse> result = patientService.search(null, true, 0, 20);

        assertThat(result.content()).isEmpty();
    }
}