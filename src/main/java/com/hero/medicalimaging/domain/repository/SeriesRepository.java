package com.hero.medicalimaging.domain.repository;

import com.hero.medicalimaging.domain.model.SeriesData;
import reactor.core.publisher.Mono;

public interface SeriesRepository {
    Mono<SeriesData> findBySeriesInstanceUid(String seriesInstanceUid);
    Mono<SeriesData> save(SeriesData series);
}
