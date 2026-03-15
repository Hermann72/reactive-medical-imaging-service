package com.hero.medicalimaging.infrastructure.persistence.r2dbc;

import com.hero.medicalimaging.infrastructure.persistence.entity.SeriesEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface SeriesR2dbcRepository extends ReactiveCrudRepository<SeriesEntity, Long> {
    Mono<SeriesEntity> findBySeriesInstanceUid(String seriesInstanceUid);
}
