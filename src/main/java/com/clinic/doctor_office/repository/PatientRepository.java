package com.clinic.doctor_office.repository;

import com.clinic.doctor_office.domain.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    /**
     * Case-insensitive partial match on first name, last name, "first last", phone and national ID.
     * An empty query matches everyone. Pass "" rather than null: "param is null" checks make
     * PostgreSQL fail with "could not determine data type of parameter".
     */
    @Query("""
            select p from Patient p
            where (:includeArchived = true or p.archived = false)
              and (lower(p.firstName) like lower(concat('%', :query, '%'))
                or lower(p.lastName) like lower(concat('%', :query, '%'))
                or lower(concat(p.firstName, ' ', p.lastName)) like lower(concat('%', :query, '%'))
                or lower(p.phone) like lower(concat('%', :query, '%'))
                or lower(p.nationalId) like lower(concat('%', :query, '%')))
            """)
    Page<Patient> search(@Param("query") String query,
                         @Param("includeArchived") boolean includeArchived,
                         Pageable pageable);

    boolean existsByNationalId(String nationalId);

    boolean existsByNationalIdAndIdNot(String nationalId, Long id);
}