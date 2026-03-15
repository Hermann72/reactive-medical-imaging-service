// infrastructure/persistence/adapter/SeriesRepositoryAdapter.java
package com.hero.medicalimaging.infrastructure.persistence.adapter;

import com.hero.medicalimaging.domain.model.SeriesData;
import com.hero.medicalimaging.domain.repository.SeriesRepository;
import com.hero.medicalimaging.infrastructure.persistence.entity.SeriesEntity;
import com.hero.medicalimaging.infrastructure.persistence.r2dbc.SeriesR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class SeriesRepositoryAdapter implements SeriesRepository {

    private final SeriesR2dbcRepository r2dbcRepository;

    @Override
    public Mono<SeriesData> findBySeriesInstanceUid(String seriesInstanceUid) {
        return r2dbcRepository.findBySeriesInstanceUid(seriesInstanceUid)
                .map(this::toDomain);
    }

    @Override
    public Mono<SeriesData> save(SeriesData series) {
        return r2dbcRepository.save(toEntity(series))
                .map(this::toDomain);
    }

    private SeriesData toDomain(SeriesEntity entity) {
        return new SeriesData(
                entity.getSeriesInstanceUid(),
                entity.getStudyInstanceUid(),
                entity.getModality(),
                new ArrayList<>()  // imágenes se cargan por separado
        );
    }

    private SeriesEntity toEntity(SeriesData series) {
        return new SeriesEntity(
                null,
                series.getSeriesInstanceUid(),
                series.getStudyInstanceUid(),
                series.getModality()
        );
    }
}