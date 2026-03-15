// infrastructure/persistence/adapter/MedicalImageRepositoryAdapter.java
package com.hero.medicalimaging.infrastructure.persistence.adapter;

import com.hero.medicalimaging.domain.model.MedicalImage;
import com.hero.medicalimaging.domain.repository.MedicalImageRepository;
import com.hero.medicalimaging.infrastructure.persistence.entity.MedicalImageEntity;
import com.hero.medicalimaging.infrastructure.persistence.r2dbc.MedicalImageR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class MedicalImageRepositoryAdapter implements MedicalImageRepository {

    private final MedicalImageR2dbcRepository r2dbcRepository;

    @Override
    public Mono<MedicalImage> findBySopInstanceUid(String sopInstanceUid) {
        return r2dbcRepository.findBySopInstanceUid(sopInstanceUid)
                .map(this::toDomain);
    }

    @Override
    public Mono<MedicalImage> save(MedicalImage image) {
        return r2dbcRepository.save(toEntity(image))
                .map(this::toDomain);
    }

    private MedicalImage toDomain(MedicalImageEntity entity) {
        return new MedicalImage(
                entity.getSopInstanceUid(),
                entity.getSeriesInstanceUid(),
                entity.getFileName(),
                entity.getStoragePath(),
                entity.getContentType()
        );
    }

    private MedicalImageEntity toEntity(MedicalImage image) {
        return new MedicalImageEntity(
                null,
                image.getSopInstanceUid(),
                image.getSeriesInstanceUid(),
                image.getFileName(),
                image.getStoragePath(),
                image.getContentType()
        );
    }
}
