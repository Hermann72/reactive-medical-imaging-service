package com.hero.medicalimaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientStudy {
    private Patient patient;
    private Study study;
    private List<SeriesData> series;
}
