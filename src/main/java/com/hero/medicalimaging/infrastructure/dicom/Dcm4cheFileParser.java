package com.hero.medicalimaging.infrastructure.dicom;

import com.hero.medicalimaging.application.dto.DicomMetadata;
import com.hero.medicalimaging.application.port.out.DicomFileParser;
import org.dcm4che3.data.Attributes;
import org.dcm4che3.data.Tag;
import org.dcm4che3.io.DicomInputStream;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class Dcm4cheFileParser implements DicomFileParser {
    private static final DateTimeFormatter DICOM_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    public Flux<DicomMetadata> parse(InputStream zipInputStream) {
        return Flux.<DicomMetadata>create(sink -> {
            try (ZipInputStream zip = new ZipInputStream(zipInputStream)) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (isDicomFile(entry)) {
                        try {
                            String realFileName = extractFileName(entry.getName());
                            byte[] bytes = zip.readAllBytes();
                            DicomMetadata metadata = extractMetadata(bytes, realFileName);
                            sink.next(metadata);
                        } catch (Exception e) {
                            sink.error(new DicomParsingException(
                                    "Error processing file: " + entry.getName(), e));
                            return;
                        }
                        zip.closeEntry();
                    }
                }
                sink.complete();
            } catch (Exception e) {
                sink.error(new DicomParsingException("Error reading ZIP file", e));
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }
    private DicomMetadata extractMetadata(byte[] dicomBytes, String realFileName) throws Exception {
        try (DicomInputStream dis = new DicomInputStream(
                new ByteArrayInputStream(dicomBytes))) {

            Attributes attrs = dis.readDataset();

            return new DicomMetadata(
                    // Patient
                    attrs.getString(Tag.PatientID),
                    attrs.getString(Tag.PatientID),
                    attrs.getString(Tag.PatientName, "").trim(),
                    parseDate(attrs.getString(Tag.PatientBirthDate)),
                    attrs.getString(Tag.PatientSex),
                    // Study
                    attrs.getString(Tag.StudyInstanceUID),
                    parseDate(attrs.getString(Tag.StudyDate)),
                    attrs.getString(Tag.StudyDescription),
                    attrs.getString(Tag.ImageLaterality),
                    attrs.getString(Tag.ViewPosition),
                    // Series
                    attrs.getString(Tag.SeriesInstanceUID),
                    attrs.getString(Tag.Modality),
                    // Image
                    attrs.getString(Tag.SOPInstanceUID),
                    realFileName,
                    "",   // storagePath → It will be defined when implement storage.
                    attrs.getString(Tag.SOPClassUID)
            );
        }
    }
    private LocalDate parseDate(String dicomDate) {
        if (dicomDate == null || dicomDate.isBlank()) return null;
        try {
            return LocalDate.parse(dicomDate, DICOM_DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    private boolean isDicomFile(ZipEntry entry) {
        if (entry.isDirectory()) return false;
        String name = entry.getName().toLowerCase();
        return name.endsWith(".dcm") || !name.contains(".");
    }
    // Extracts only the filename, ignoring folders from the ZIP file
    private String extractFileName(String entryName) {
        int lastSlash = entryName.lastIndexOf('/');
        return lastSlash >= 0 ? entryName.substring(lastSlash + 1) : entryName;
    }
}
