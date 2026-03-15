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
public class Patient {
    private String patientId;
    private String documentNumber;
    private String fullName;
    private LocalDate birthDate;
    private String sex;
}
