package com.hero.medicalimaging.application.service;

import com.hero.medicalimaging.application.dto.DicomMetadata;
import com.hero.medicalimaging.application.port.in.ProcessDicomZipUseCase;
import com.hero.medicalimaging.application.port.out.DicomFileParser;
import com.hero.medicalimaging.domain.model.MedicalImage;
import com.hero.medicalimaging.domain.model.Patient;
import com.hero.medicalimaging.domain.model.SeriesData;
import com.hero.medicalimaging.domain.model.Study;
import com.hero.medicalimaging.domain.repository.MedicalImageRepository;
import com.hero.medicalimaging.domain.repository.PatientRepository;
import com.hero.medicalimaging.domain.repository.SeriesRepository;
import com.hero.medicalimaging.domain.repository.StudyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.InputStream;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class DicomIngestionService implements ProcessDicomZipUseCase {

    private final DicomFileParser dicomFileParser;
    private final PatientRepository patientRepository;
    private final StudyRepository studyRepository;
    private final SeriesRepository seriesRepository;
    private final MedicalImageRepository medicalImageRepository;
    @Override
    public Mono<Void> process(InputStream zipInputStream) {
        return dicomFileParser.parse(zipInputStream)
                .switchIfEmpty(Flux.error(new IllegalArgumentException(
                        "The .zip file does not contain valid DICOM images.")))
                .concatMap(this::processMetadata)
                .then();
    }
    private Mono<Void> processMetadata(DicomMetadata metadata) {
        return upsertPatient(metadata)
                .flatMap(patient -> upsertStudy(metadata))
                .flatMap(study -> upsertSeries(metadata))
                .flatMap(series -> upsertImage(metadata))
                .then();
    }

    // If the patient exists, it is returned; otherwise, it is created.
    private Mono<Patient> upsertPatient(DicomMetadata metadata) {
        return patientRepository.findByPatientId(metadata.patientId())
                .switchIfEmpty(Mono.defer(() -> {
                    Patient newPatient = new Patient(
                            metadata.patientId(),
                            metadata.documentNumber(),
                            metadata.fullName(),
                            metadata.birthDate(),
                            metadata.sex()
                    );
                    return patientRepository.save(newPatient);
                }));
    }

    // Si el study existe, lo retorna. Si no, lo crea.
    private Mono<Study> upsertStudy(DicomMetadata metadata) {
        return studyRepository.findByStudyInstanceUid(metadata.studyInstanceUid())
                .switchIfEmpty(Mono.defer(() -> {
                    Study newStudy = new Study(
                            metadata.studyInstanceUid(),
                            metadata.patientId(),
                            metadata.studyDate(),
                            metadata.studyDescription(),
                            metadata.laterality(),
                            metadata.viewPosition()
                    );
                    return studyRepository.save(newStudy);
                }));
    }

    // Si la serie existe, la retorna. Si no, la crea.
    private Mono<SeriesData> upsertSeries(DicomMetadata metadata) {
        return seriesRepository.findBySeriesInstanceUid(metadata.seriesInstanceUid())
                .switchIfEmpty(Mono.defer(() -> {
                    SeriesData newSeries = new SeriesData(
                            metadata.seriesInstanceUid(),
                            metadata.studyInstanceUid(),
                            metadata.modality(),
                            new ArrayList<>()
                    );
                    return seriesRepository.save(newSeries);
                }));
    }

    // Las imágenes siempre se agregan si no existen (por sopInstanceUid)
    private Mono<MedicalImage> upsertImage(DicomMetadata metadata) {
        return medicalImageRepository.findBySopInstanceUid(metadata.sopInstanceUid())
                .switchIfEmpty(Mono.defer(() -> {
                    MedicalImage newImage = new MedicalImage(
                            metadata.sopInstanceUid(),
                            metadata.seriesInstanceUid(),
                            metadata.fileName(),
                            metadata.storagePath(),
                            metadata.contentType()
                    );
                    return medicalImageRepository.save(newImage);
                }));
    }
}
