package com.hero.medicalimaging.infrastructure.persistence.r2dbc;

import com.hero.medicalimaging.infrastructure.persistence.entity.PatientEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PatientR2dbcRepository extends ReactiveCrudRepository<PatientEntity, Long> {
    Mono<PatientEntity> findByPatientId(String patientId);
}
