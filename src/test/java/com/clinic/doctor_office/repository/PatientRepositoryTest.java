package com.clinic.doctor_office.repository;

import com.clinic.doctor_office.domain.Gender;
import com.clinic.doctor_office.domain.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class PatientRepositoryTest {

    private static final Pageable PAGE = PageRequest.of(0, 20, Sort.by("lastName", "firstName"));

    @Autowired
    private PatientRepository patientRepository;

    private static Patient patient(String first, String last, String phone, String nationalId, boolean archived) {
        return Patient.builder().firstName(first).lastName(last).dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(Gender.MALE).phone(phone).nationalId(nationalId).archived(archived).build();
    }

    @BeforeEach
    void setUp() {
        patientRepository.saveAll(List.of(
                patient("Amine", "Ben Salah", "98765432", "12345678", false),
                patient("Sarra", "Trabelsi", "22111333", "87654321", false),
                patient("Karim", "Ben Ali", "55123456", null, false),
                patient("Old", "Archived", "99000111", "11112222", true)));
    }

    @Test
    void search_emptyQuery_returnsActivePatientsSortedByLastName() {
        Page<Patient> result = patientRepository.search("", false, PAGE);

        assertThat(result.getContent()).extracting(Patient::getLastName)
                .containsExactly("Ben Ali", "Ben Salah", "Trabelsi");
    }

    @Test
    void search_isCaseInsensitiveAndPartial() {
        Page<Patient> result = patientRepository.search("BEN", false, PAGE);

        assertThat(result.getContent()).extracting(Patient::getFirstName).containsExactly("Karim", "Amine");
    }

    @Test
    void search_matchesFullName() {
        Page<Patient> result = patientRepository.search("amine ben", false, PAGE);

        assertThat(result.getContent()).extracting(Patient::getFirstName).containsExactly("Amine");
    }

    @Test
    void search_matchesPhoneAndNationalId() {
        assertThat(patientRepository.search("2211", false, PAGE).getContent())
                .extracting(Patient::getFirstName).containsExactly("Sarra");
        assertThat(patientRepository.search("4321", false, PAGE).getContent())
                .extracting(Patient::getFirstName).containsExactly("Sarra");
    }

    @Test
    void search_excludesArchivedUnlessAsked() {
        assertThat(patientRepository.search("Archived", false, PAGE).getContent()).isEmpty();
        assertThat(patientRepository.search("Archived", true, PAGE).getContent()).hasSize(1);
        assertThat(patientRepository.search("", true, PAGE).getTotalElements()).isEqualTo(4);
    }

    @Test
    void search_paginates() {
        Page<Patient> result = patientRepository.search("", false, PageRequest.of(0, 2, Sort.by("lastName")));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(2);
    }

    @Test
    void existsByNationalId_andExcludingId() {
        Long amineId = patientRepository.search("Amine", false, PAGE).getContent().get(0).getId();

        assertThat(patientRepository.existsByNationalId("12345678")).isTrue();
        assertThat(patientRepository.existsByNationalId("00000000")).isFalse();
        assertThat(patientRepository.existsByNationalIdAndIdNot("12345678", amineId)).isFalse();
        assertThat(patientRepository.existsByNationalIdAndIdNot("12345678", amineId + 1000)).isTrue();
    }

    @Test
    void database_rejectsDuplicateNationalId_butAllowsSeveralNulls() {
        assertThatThrownBy(() -> patientRepository.saveAndFlush(
                patient("Dup", "Licate", "20000000", "12345678", false)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void database_allowsSeveralPatientsWithoutNationalId() {
        assertThatCode(() -> patientRepository.saveAndFlush(
                patient("No", "Id", "20000001", null, false))).doesNotThrowAnyException();
    }
}