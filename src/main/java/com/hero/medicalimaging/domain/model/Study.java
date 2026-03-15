package com.hero.medicalimaging.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Study {
    private String studyInstanceUid;
    private String patientId;
    private LocalDate studyDate;
    private String description;
    private String laterality;
    private String viewPosition;
}
