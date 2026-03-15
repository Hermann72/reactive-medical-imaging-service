package com.hero.medicalimaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalImage {
    private String sopInstanceUid;
    private String seriesInstanceUid;
    private String fileName;
    private String storagePath;
    private String contentType;
}
