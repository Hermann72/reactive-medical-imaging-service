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
@Table("patients")
public class PatientEntity {

    @Id
    private Long id;
    private String patientId;
    private String documentNumber;
    private String fullName;
    private LocalDate birthDate;
    private String sex;
}
