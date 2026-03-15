package com.hero.medicalimaging.presentation.controller;

import com.hero.medicalimaging.application.port.in.ProcessDicomZipUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.BodyInserters;
import reactor.core.publisher.Mono;

import java.io.InputStream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = {DicomUploadController.class, GlobalExceptionHandler.class})
class DicomUploadControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProcessDicomZipUseCase processDicomZipUseCase;

    @Test
    @DisplayName("Debe retornar 200 cuando el ZIP es procesado correctamente")
    void shouldReturn200WhenZipIsProcessedSuccessfully() {
        when(processDicomZipUseCase.process(any(InputStream.class)))
                .thenReturn(Mono.empty());

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ClassPathResource("test-files/sample.zip"))
                .filename("sample.zip");

        webTestClient.post()
                .uri("/api/v1/dicom/upload")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("SUCCESS");
    }

    @Test
    @DisplayName("Debe retornar 400 cuando se envía un archivo que no es ZIP")
    void shouldReturn400WhenFileIsNotZip() {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ClassPathResource("test-files/sample.pdf"))
                .filename("sample.pdf");

        webTestClient.post()
                .uri("/api/v1/dicom/upload")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(builder.build()))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("BAD_REQUEST")
                .jsonPath("$.status").isEqualTo(400);
    }
}
