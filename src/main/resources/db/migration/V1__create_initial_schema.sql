CREATE TABLE IF NOT EXISTS patients (
    id              BIGSERIAL PRIMARY KEY,
    patient_id      VARCHAR(255) NOT NULL UNIQUE,
    document_number VARCHAR(255),
    full_name       VARCHAR(255),
    birth_date      DATE,
    sex             VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS studies (
    id                 BIGSERIAL PRIMARY KEY,
    study_instance_uid VARCHAR(255) NOT NULL UNIQUE,
    patient_id         VARCHAR(255) NOT NULL REFERENCES patients(patient_id),
    study_date         DATE,
    description        VARCHAR(255),
    laterality         VARCHAR(50),
    view_position      VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS series (
    id                  BIGSERIAL PRIMARY KEY,
    series_instance_uid VARCHAR(255) NOT NULL UNIQUE,
    study_instance_uid  VARCHAR(255) NOT NULL REFERENCES studies(study_instance_uid),
    modality            VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS medical_images (
    id                  BIGSERIAL PRIMARY KEY,
    sop_instance_uid    VARCHAR(255) NOT NULL UNIQUE,
    series_instance_uid VARCHAR(255) NOT NULL REFERENCES series(series_instance_uid),
    file_name           VARCHAR(255),
    storage_path        VARCHAR(500),
    content_type        VARCHAR(255)
);