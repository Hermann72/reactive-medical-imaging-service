package com.hero.medicalimaging.application.port.in;

import reactor.core.publisher.Mono;
import java.io.InputStream;

public interface ProcessDicomZipUseCase {
    Mono<Void> process(InputStream zipInputStream);
}
