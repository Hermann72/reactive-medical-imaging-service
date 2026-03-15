package com.hero.medicalimaging.application.service;

import com.hero.medicalimaging.application.dto.DicomMetadata;
import com.hero.medicalimaging.application.port.out.DicomFileParser;
import com.hero.medicalimaging.domain.model.MedicalImage;
import com.hero.medicalimaging.domain.model.Patient;
import com.hero.medicalimaging.domain.model.SeriesData;
import com.hero.medicalimaging.domain.model.Study;
import com.hero.medicalimaging.domain.repository.MedicalImageRepository;
import com.hero.medicalimaging.domain.repository.PatientRepository;
import com.hero.medicalimaging.domain.repository.SeriesRepository;
import com.hero.medicalimaging.domain.repository.StudyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DicomIngestionServiceTest {

    @Mock
    private DicomFileParser dicomFileParser;
    @Mock private PatientRepository patientRepository;
    @Mock private StudyRepository studyRepository;
    @Mock private SeriesRepository seriesRepository;
    @Mock private MedicalImageRepository medicalImageRepository;

    @InjectMocks
    private DicomIngestionService service;

    private DicomMetadata sampleMetadata;

    @BeforeEach
    void setUp() {
        sampleMetadata = new DicomMetadata(
                "PAT001",
                "DOC001",
                "PATIÑO PATIÑO GLORIA AMPARO",
                LocalDate.of(1980, 5, 15),
                "F",
                "1.3.6.1.4.1.STUDY001",
                LocalDate.of(2024, 11, 28),
                "MAMMOGRAPHY",
                "L",
                "CC",
                "1.3.6.1.4.1.SERIES001",
                "MG",
                "1.3.6.1.4.1.SOP001",
                "LCC_28889_Enhanced.dcm",
                "",
                "1.2.840.10008.5.1.4.1.1.1"
        );
    }

    @Test
    @DisplayName("Must create a new patient when one does not exists in the DB")
    void shouldCreateNewPatientWhenNotExists() {
        // Arrange
        when(dicomFileParser.parse(any(InputStream.class)))
                .thenReturn(Flux.just(sampleMetadata));
        when(patientRepository.findByPatientId("PAT001"))
                .thenReturn(Mono.empty()); // no existe
        when(patientRepository.save(any(Patient.class)))
                .thenReturn(Mono.just(buildPatient()));
        when(studyRepository.findByStudyInstanceUid(anyString()))
                .thenReturn(Mono.empty());
        when(studyRepository.save(any(Study.class)))
                .thenReturn(Mono.just(buildStudy()));
        when(seriesRepository.findBySeriesInstanceUid(anyString()))
                .thenReturn(Mono.empty());
        when(seriesRepository.save(any(SeriesData.class)))
                .thenReturn(Mono.just(buildSeries()));
        when(medicalImageRepository.findBySopInstanceUid(anyString()))
                .thenReturn(Mono.empty());
        when(medicalImageRepository.save(any(MedicalImage.class)))
                .thenReturn(Mono.just(buildImage()));

        // Act & Assert
        StepVerifier.create(service.process(InputStream.nullInputStream()))
                .verifyComplete();

        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    @Test
    @DisplayName("Should not create a patient when one already exists in the database.")
    void shouldNotCreatePatientWhenAlreadyExists() {
        // Arrange
        when(dicomFileParser.parse(any(InputStream.class)))
                .thenReturn(Flux.just(sampleMetadata));
        when(patientRepository.findByPatientId("PAT001"))
                .thenReturn(Mono.just(buildPatient())); // ya existe
        when(studyRepository.findByStudyInstanceUid(anyString()))
                .thenReturn(Mono.empty());
        when(studyRepository.save(any(Study.class)))
                .thenReturn(Mono.just(buildStudy()));
        when(seriesRepository.findBySeriesInstanceUid(anyString()))
                .thenReturn(Mono.empty());
        when(seriesRepository.save(any(SeriesData.class)))
                .thenReturn(Mono.just(buildSeries()));
        when(medicalImageRepository.findBySopInstanceUid(anyString()))
                .thenReturn(Mono.empty());
        when(medicalImageRepository.save(any(MedicalImage.class)))
                .thenReturn(Mono.just(buildImage()));

        // Act & Assert
        StepVerifier.create(service.process(InputStream.nullInputStream()))
                .verifyComplete();

        // El save de patient NUNCA debe llamarse
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("It should throw an error when the ZIP file does not contain DICOM files.")
    void shouldThrowErrorWhenZipHasNoDicomFiles() {
        // Arrange
        when(dicomFileParser.parse(any(InputStream.class)))
                .thenReturn(Flux.empty()); // ZIP vacío o sin DICOMs

        // Act & Assert
        StepVerifier.create(service.process(InputStream.nullInputStream()))
                .expectErrorMatches(ex ->
                        ex instanceof IllegalArgumentException &&
                                ex.getMessage().contains("does not contain valid DICOM images"))
                .verify();
    }

    // Helpers

    private Patient buildPatient() {
        return new Patient("PAT001", "DOC001",
                "PATIÑO PATIÑO GLORIA AMPARO",
                LocalDate.of(1980, 5, 15), "F");
    }

    private Study buildStudy() {
        return new Study("1.3.6.1.4.1.STUDY001", "PAT001",
                LocalDate.of(2024, 11, 28), "MAMMOGRAPHY", "L", "CC");
    }

    private SeriesData buildSeries() {
        return new SeriesData("1.3.6.1.4.1.SERIES001",
                "1.3.6.1.4.1.STUDY001", "MG", new ArrayList<>());
    }

    private MedicalImage buildImage() {
        return new MedicalImage("1.3.6.1.4.1.SOP001",
                "1.3.6.1.4.1.SERIES001",
                "LCC_28889_Enhanced.dcm", "", "1.2.840.10008.5.1.4.1.1.1");
    }
}
