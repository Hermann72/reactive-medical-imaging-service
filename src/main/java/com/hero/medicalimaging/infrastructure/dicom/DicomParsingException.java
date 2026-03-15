package com.hero.medicalimaging.infrastructure.dicom;

public class DicomParsingException extends RuntimeException {
    public DicomParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
