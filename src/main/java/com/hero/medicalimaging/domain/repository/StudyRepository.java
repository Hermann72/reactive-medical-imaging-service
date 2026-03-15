package com.hero.medicalimaging.domain.repository;

import com.hero.medicalimaging.domain.model.Study;
import reactor.core.publisher.Mono;

public interface StudyRepository {
    Mono<Study> findByStudyInstanceUid(String studyInstanceUid);
    Mono<Study> save(Study study);
}
