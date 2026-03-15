package com.hero.medicalimaging.application.port.out;

import com.hero.medicalimaging.application.dto.DicomMetadata;
import reactor.core.publisher.Flux;

import java.io.InputStream;

public interface DicomFileParser {
    Flux<DicomMetadata> parse(InputStream zipInputStream);
}
