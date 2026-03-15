package com.hero.medicalimaging.infrastructure.persistence.adapter;

import com.hero.medicalimaging.domain.model.Study;
import com.hero.medicalimaging.domain.repository.StudyRepository;
import com.hero.medicalimaging.infrastructure.persistence.entity.StudyEntity;
import com.hero.medicalimaging.infrastructure.persistence.r2dbc.StudyR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class StudyRepositoryAdapter implements StudyRepository {

    private final StudyR2dbcRepository r2dbcRepository;
    @Override
    public Mono<Study> findByStudyInstanceUid(String studyInstanceUid) {
        return r2dbcRepository.findByStudyInstanceUid(studyInstanceUid)
                .map(this::toDomain);
    }

    @Override
    public Mono<Study> save(Study study) {
        return r2dbcRepository.save(toEntity(study))
                .map(this::toDomain);
    }

    private Study toDomain(StudyEntity entity) {
        return new Study(
                entity.getStudyInstanceUid(),
                entity.getPatientId(),
                entity.getStudyDate(),
                entity.getDescription(),
                entity.getLaterality(),
                entity.getViewPosition()
        );
    }

    private StudyEntity toEntity(Study study) {
        return new StudyEntity(
                null,
                study.getStudyInstanceUid(),
                study.getPatientId(),
                study.getStudyDate(),
                study.getDescription(),
                study.getLaterality(),
                study.getViewPosition()
        );
    }
}
