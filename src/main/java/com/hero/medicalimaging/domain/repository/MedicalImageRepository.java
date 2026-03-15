package com.hero.medicalimaging.domain.repository;

import com.hero.medicalimaging.domain.model.MedicalImage;
import reactor.core.publisher.Mono;

public interface MedicalImageRepository {
    Mono<MedicalImage> findBySopInstanceUid(String sopInstanceUid);
    Mono<MedicalImage> save(MedicalImage image);
}
