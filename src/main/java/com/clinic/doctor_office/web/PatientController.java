package com.clinic.doctor_office.web;

import com.clinic.doctor_office.dto.PageResponse;
import com.clinic.doctor_office.dto.PatientRequest;
import com.clinic.doctor_office.dto.PatientResponse;
import com.clinic.doctor_office.dto.PatientSummaryResponse;
import com.clinic.doctor_office.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Patient endpoints. DOCTOR inherits ASSISTANT through the role hierarchy, so both are allowed.
 */
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ASSISTANT')")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    public ResponseEntity<PatientResponse> register(@Valid @RequestBody PatientRequest request) {
        PatientResponse created = patientService.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public PatientResponse getById(@PathVariable("id") Long id) {
        return patientService.getById(id);
    }

    @GetMapping
    public PageResponse<PatientSummaryResponse> search(
            @RequestParam(name = "query", required = false) String query,
            @RequestParam(name = "includeArchived", defaultValue = "false") boolean includeArchived,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return patientService.search(query, includeArchived, page, size);
    }

    @PutMapping("/{id}")
    public PatientResponse update(@PathVariable("id") Long id, @Valid @RequestBody PatientRequest request) {
        return patientService.update(id, request);
    }

    @PostMapping("/{id}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archive(@PathVariable("id") Long id) {
        patientService.archive(id);
    }
}