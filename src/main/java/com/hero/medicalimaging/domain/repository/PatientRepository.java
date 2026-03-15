package com.hero.medicalimaging.domain.repository;

import com.hero.medicalimaging.domain.model.Patient;
import reactor.core.publisher.Mono;

public interface PatientRepository {
    Mono<Patient> findByPatientId(String patientId);
    Mono<Patient> save(Patient patient);
}
