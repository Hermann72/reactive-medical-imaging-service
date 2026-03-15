package com.hero.medicalimaging.application.dto;

import java.time.LocalDate;

public record DicomMetadata(
        // Patient
        String patientId,
        String documentNumber,
        String fullName,
        LocalDate birthDate,
        String sex,

        // Study
        String studyInstanceUid,
        LocalDate studyDate,
        String studyDescription,
        String laterality,
        String viewPosition,

        // Series
        String seriesInstanceUid,
        String modality,


        // Image
        String sopInstanceUid,
        String fileName,
        String storagePath,
        String contentType
) {
}
