package com.hero.medicalimaging.infrastructure.persistence.adapter;

import com.hero.medicalimaging.domain.model.Patient;
import com.hero.medicalimaging.domain.repository.PatientRepository;
import com.hero.medicalimaging.infrastructure.persistence.entity.PatientEntity;
import com.hero.medicalimaging.infrastructure.persistence.r2dbc.PatientR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PatientRepositoryAdapter implements PatientRepository {

    private final PatientR2dbcRepository r2dbcRepository;

    @Override
    public Mono<Patient> findByPatientId(String patientId) {
        return r2dbcRepository.findByPatientId(patientId)
                .map(this::toDomain);
    }

    @Override
    public Mono<Patient> save(Patient patient) {
        return r2dbcRepository.save(toEntity(patient))
                .map(this::toDomain);
    }

    private Patient toDomain(PatientEntity entity) {
        return new Patient(
                entity.getPatientId(),
                entity.getDocumentNumber(),
                entity.getFullName(),
                entity.getBirthDate(),
                entity.getSex()
        );
    }

    private PatientEntity toEntity(Patient patient) {
        return new PatientEntity(
                null,  // id lo genera la BD
                patient.getPatientId(),
                patient.getDocumentNumber(),
                patient.getFullName(),
                patient.getBirthDate(),
                patient.getSex()
        );
    }
}