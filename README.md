# 🏥 Reactive Medical Imaging Service

A reactive microservice for ingesting **DICOM medical images** from `.zip` files, built with **Clean Architecture** (Ports & Adapters), **Spring WebFlux**, and **R2DBC**.

---

## 📐 Architecture

This project implements **Clean Architecture** with strict layer separation. Dependencies only flow inward — the domain knows nothing about Spring, R2DBC, or dcm4che.

```
presentation/          ← HTTP layer (WebFlux controllers)
    ↓
application/           ← Use cases, ports, DTOs
    ↓
domain/                ← Entities, repository interfaces (pure Java)
    ↑
infrastructure/        ← R2DBC adapters, dcm4che parser, Flyway
```

### Package Structure

```
src/main/java/com/hero/medicalimaging/
├── domain/
│   ├── model/                  # Patient, Study, SeriesData, MedicalImage
│   ├── repository/             # Repository interfaces (ports)
│   └── exception/              # Domain exceptions
├── application/
│   ├── port/
│   │   ├── in/                 # ProcessDicomZipUseCase
│   │   └── out/                # DicomFileParser
│   ├── dto/                    # DicomMetadata record
│   └── service/                # DicomIngestionService
├── infrastructure/
│   ├── dicom/                  # Dcm4cheFileParser (dcm4che integration)
│   └── persistence/
│       ├── entity/             # R2DBC @Table entities
│       ├── r2dbc/              # ReactiveCrudRepository interfaces
│       └── adapter/            # Repository adapters (domain ↔ R2DBC)
└── presentation/
    ├── controller/             # DicomUploadController, GlobalExceptionHandler
    └── dto/                    # UploadResponseDto, ErrorResponseDto
```

---

## 🔄 Data Flow

```
HTTP POST /api/v1/dicom/upload (.zip)
  → DicomUploadController
    → DicomIngestionService (ProcessDicomZipUseCase)
      → Dcm4cheFileParser       — extracts DICOM tags → DicomMetadata
      → PatientRepositoryAdapter   — upsert Patient
      → StudyRepositoryAdapter     — upsert Study
      → SeriesRepositoryAdapter    — upsert SeriesData
      → MedicalImageRepositoryAdapter — upsert MedicalImage
        → PostgreSQL (R2DBC)
```

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Language |
| Spring Boot 3.3 | Framework |
| Spring WebFlux | Reactive HTTP layer |
| Spring Data R2DBC | Reactive database access |
| PostgreSQL | Database |
| dcm4che 5.29.0 | DICOM file parsing |
| Flyway | Database migrations |
| Lombok | Boilerplate reduction |
| JUnit 5 + Mockito | Unit testing |
| StepVerifier | Reactive stream testing |

---

## 🗃️ Domain Model

```
Patient
└── Study (1..*)
    └── SeriesData (1..*)
        └── MedicalImage (1..*)
```

| Entity | Key Identifier | Description |
|---|---|---|
| `Patient` | `patientId` | DICOM PatientID tag |
| `Study` | `studyInstanceUid` | DICOM StudyInstanceUID tag |
| `SeriesData` | `seriesInstanceUid` | DICOM SeriesInstanceUID tag |
| `MedicalImage` | `sopInstanceUid` | DICOM SOPInstanceUID tag |

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Gradle 8.5+
- PostgreSQL 14+

### 1. Clone the repository

```bash
git clone https://github.com/Hermann72/reactive-medical-imaging-service.git
cd reactive-medical-imaging-service
```

### 2. Create the database

```sql
CREATE DATABASE dicom_db;
```

### 3. Configure `application.yml`

```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://localhost:5432/dicom_db
    username: your_username
    password: your_password
  datasource:
    url: jdbc:postgresql://localhost:5432/dicom_db
    username: your_username
    password: your_password
```

### 4. Run the application

```bash
.\gradlew.bat bootRun        # Windows
./gradlew bootRun            # macOS / Linux
```

Flyway will automatically create all tables on startup.

---

## 📡 API Reference

### Upload DICOM ZIP

```
POST /api/v1/dicom/upload
Content-Type: multipart/form-data
```

| Parameter | Type | Description |
|---|---|---|
| `file` | `File` | `.zip` file containing `.dcm` images |

**Success Response `200 OK`:**
```json
{
    "status": "SUCCESS",
    "message": "Archivo DICOM procesado correctamente",
    "filesProcessed": 1
}
```

**Error Response `400 Bad Request`:**
```json
{
    "status": 400,
    "error": "DICOM_PARSING_ERROR",
    "message": "Error procesando archivo: imagen.dcm",
    "timestamp": "2026-03-14T21:00:00"
}
```

---

## 🧪 Running Tests

```bash
.\gradlew.bat test                      # Run all tests
.\gradlew.bat test --tests "*.Service*" # Run service tests only
.\gradlew.bat test --tests "*.Controller*" # Run controller tests only
```

### Test Coverage

| Class | Type | Description |
|---|---|---|
| `DicomIngestionServiceTest` | Unit | Upsert logic, empty ZIP validation |
| `DicomUploadControllerTest` | WebFlux | HTTP 200/400 responses |

---

## 📁 ZIP File Format

The service accepts `.zip` files with the following structure:

```
archive.zip
└── study_folder/
    ├── image1.dcm
    ├── image2.dcm
    └── image3.dcm
```

Files without `.dcm` extension but without any extension are also accepted (common in DICOM exports).

---

## ⚙️ Key Design Decisions

**Why `concatMap` instead of `flatMap`?**
Multiple DICOM files in the same ZIP often belong to the same patient. Using `flatMap` would process them in parallel, causing duplicate key violations on insert. `concatMap` ensures sequential processing, making the upsert logic safe.

**Why R2DBC instead of JPA?**
The service is fully reactive (WebFlux). JPA uses blocking I/O which would block Netty's event loop threads. R2DBC provides non-blocking database access consistent with the reactive stack.

**Why is dcm4che only in `infrastructure/`?**
Clean Architecture dictates that the domain must not depend on external libraries. `Dcm4cheFileParser` implements the `DicomFileParser` port from the `application` layer, keeping dcm4che isolated to infrastructure.

---

## 📄 License

MIT License — feel free to use this project as a reference or starting point.
