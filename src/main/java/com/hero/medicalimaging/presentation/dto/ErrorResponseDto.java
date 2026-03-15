package com.hero.medicalimaging.presentation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
public record ErrorResponseDto (
        int status,
        String error,
        String message,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime timestamp
        ){
    public static ErrorResponseDto of(int status, String error, String message) {
        return new ErrorResponseDto(status, error, message, LocalDateTime.now());
    }
}


