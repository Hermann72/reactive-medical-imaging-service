package com.hero.medicalimaging.domain.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeriesData {
    private String seriesInstanceUid;
    private String studyInstanceUid;
    private String modality;
    private List<MedicalImage> images;
}
