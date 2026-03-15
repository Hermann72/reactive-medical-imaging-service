package com.hero.medicalimaging.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table("series")
public class SeriesEntity {

    @Id
    private Long id;
    private String seriesInstanceUid;
    private String studyInstanceUid;
    private String modality;
}
