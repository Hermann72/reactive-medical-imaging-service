package com.hero.medicalimaging.presentation.controller;

import com.hero.medicalimaging.application.port.in.ProcessDicomZipUseCase;
import com.hero.medicalimaging.presentation.dto.UploadResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;

@RestController
@RequestMapping("/api/v1/dicom")
@RequiredArgsConstructor
public class DicomUploadController {

    private final ProcessDicomZipUseCase processDicomZipUseCase;
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<UploadResponseDto>> upload(
            @RequestPart("file") FilePart filePart) {

        String fileName = filePart.filename();
        if (!fileName.toLowerCase().endsWith(".zip")) {
            return Mono.error(new IllegalArgumentException(
                    "The file must be a .zip. Received:" + fileName));
        }

        return DataBufferUtils.join(filePart.content())  // securely joins all chunks
                .flatMap(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);  // frees up buffer memory
                    return processDicomZipUseCase.process(new ByteArrayInputStream(bytes));
                })
                .then(Mono.just(ResponseEntity.ok(UploadResponseDto.success(1))));
    }
}
