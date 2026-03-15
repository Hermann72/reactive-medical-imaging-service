package com.hero.medicalimaging.infrastructure.persistence.r2dbc;

import com.hero.medicalimaging.infrastructure.persistence.entity.MedicalImageEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface MedicalImageR2dbcRepository extends ReactiveCrudRepository<MedicalImageEntity, Long> {
    Mono<MedicalImageEntity> findBySopInstanceUid(String sopInstanceUid);
}
