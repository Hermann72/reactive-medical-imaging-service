package com.hero.medicalimaging.infrastructure.persistence.r2dbc;

import com.hero.medicalimaging.infrastructure.persistence.entity.StudyEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface StudyR2dbcRepository extends ReactiveCrudRepository<StudyEntity, Long> {
    Mono<StudyEntity> findByStudyInstanceUid(String studyInstanceUid);
}
