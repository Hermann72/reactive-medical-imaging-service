package com.hero.medicalimaging.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table("studies")
public class StudyEntity {

    @Id
    private Long id;
    private String studyInstanceUid;
    private String patientId;
    private LocalDate studyDate;
    private String description;
    private String laterality;
    private String viewPosition;

}
