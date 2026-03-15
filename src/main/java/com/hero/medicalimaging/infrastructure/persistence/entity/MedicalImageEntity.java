package com.hero.medicalimaging.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table("medical_images")
public class MedicalImageEntity {

    @Id
    private Long id;
    private String sopInstanceUid;
    private String seriesInstanceUid;
    private String fileName;
    private String storagePath;
    private String contentType;
}
