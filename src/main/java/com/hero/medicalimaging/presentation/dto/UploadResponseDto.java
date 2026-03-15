package com.hero.medicalimaging.presentation.dto;

public record UploadResponseDto(
        String status,
        String message,
        int filesProcessed
) {
    public static UploadResponseDto success(int filesProcessed) {
        return new UploadResponseDto(
                "SUCCESS",
                "Archivo DICOM procesado correctamente",
                filesProcessed
        );
    }

    public static UploadResponseDto error(String message) {
        return new UploadResponseDto(
                "ERROR",
                message,
                0
        );
    }
}
