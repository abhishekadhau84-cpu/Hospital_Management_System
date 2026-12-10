-- Hospital management schema (MySQL 8)
CREATE DATABASE IF NOT EXISTS hms CHARACTER SET utf8mb4;
USE hms;

CREATE TABLE department (
  id   BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE doctor (
  id             BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name      VARCHAR(120) NOT NULL,
  specialization VARCHAR(80)  NOT NULL,
  department_id  BIGINT NOT NULL,
  phone          VARCHAR(20),
  email          VARCHAR(120) UNIQUE,
  active         BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_doctor_dept FOREIGN KEY (department_id) REFERENCES department(id)
);

CREATE TABLE patient (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  mrn           VARCHAR(20)  NOT NULL UNIQUE,         -- medical record number
  full_name     VARCHAR(120) NOT NULL,
  date_of_birth DATE NOT NULL,
  gender        ENUM('MALE','FEMALE','OTHER') NOT NULL,
  phone         VARCHAR(20),
  address       VARCHAR(255),
  blood_group   VARCHAR(5),
  emergency_contact VARCHAR(120),
  allergies     VARCHAR(255),
  archived      BOOLEAN NOT NULL DEFAULT FALSE,
  archived_at   DATETIME NULL,
  archive_reason VARCHAR(255) NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_patient_name (full_name)
);

CREATE TABLE app_user (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name     VARCHAR(120) NOT NULL,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  role          ENUM('ADMIN','DOCTOR','NURSE','RECEPTION','PATIENT') NOT NULL,
  patient_id    BIGINT NULL,                 -- set for PATIENT accounts
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_user_patient FOREIGN KEY (patient_id) REFERENCES patient(id)
);

CREATE TABLE appointment (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT NOT NULL,
  doctor_id  BIGINT NOT NULL,
  starts_at  DATETIME NOT NULL,
  ends_at    DATETIME NOT NULL,
  status     ENUM('SCHEDULED','COMPLETED','CANCELLED','NO_SHOW') NOT NULL DEFAULT 'SCHEDULED',
  reason     VARCHAR(255),
  CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
  CONSTRAINT fk_appt_doctor  FOREIGN KEY (doctor_id)  REFERENCES doctor(id),
  CONSTRAINT chk_appt_time CHECK (ends_at > starts_at),
  INDEX idx_appt_doctor_time (doctor_id, starts_at),
  INDEX idx_appt_patient (patient_id)
);

CREATE TABLE ward (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(80) NOT NULL UNIQUE,
  department_id BIGINT NOT NULL,
  capacity      INT NOT NULL CHECK (capacity > 0),
  CONSTRAINT fk_ward_dept FOREIGN KEY (department_id) REFERENCES department(id)
);

CREATE TABLE bed (
  id      BIGINT AUTO_INCREMENT PRIMARY KEY,
  ward_id BIGINT NOT NULL,
  label   VARCHAR(20) NOT NULL,
  status  ENUM('FREE','OCCUPIED','CLEANING') NOT NULL DEFAULT 'FREE',
  CONSTRAINT fk_bed_ward FOREIGN KEY (ward_id) REFERENCES ward(id),
  UNIQUE KEY uq_bed_label (ward_id, label)
);

CREATE TABLE admission (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id    BIGINT NOT NULL,
  bed_id        BIGINT NOT NULL,
  doctor_id     BIGINT NOT NULL,
  admitted_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  discharged_at DATETIME NULL,
  diagnosis     VARCHAR(255),
  CONSTRAINT fk_adm_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
  CONSTRAINT fk_adm_bed     FOREIGN KEY (bed_id)     REFERENCES bed(id),
  CONSTRAINT fk_adm_doctor  FOREIGN KEY (doctor_id)  REFERENCES doctor(id),
  INDEX idx_adm_open (patient_id, discharged_at)
);

CREATE TABLE bill (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id   BIGINT NOT NULL,
  admission_id BIGINT NULL,
  description  VARCHAR(255),
  amount       DECIMAL(12,2) NOT NULL CHECK (amount >= 0),
  status       ENUM('PENDING','PAID') NOT NULL DEFAULT 'PENDING',
  issued_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_bill_patient   FOREIGN KEY (patient_id)   REFERENCES patient(id),
  CONSTRAINT fk_bill_admission FOREIGN KEY (admission_id) REFERENCES admission(id)
);

CREATE TABLE clinical_note (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id BIGINT NOT NULL,
  author     VARCHAR(120) NOT NULL,
  note       VARCHAR(2000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_note_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
  INDEX idx_note_patient (patient_id, created_at)
);

CREATE TABLE prescription (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  patient_id    BIGINT NOT NULL,
  prescriber    VARCHAR(120) NOT NULL,
  drug          VARCHAR(120) NOT NULL,
  dose          VARCHAR(60)  NOT NULL,
  frequency     VARCHAR(60)  NOT NULL,
  duration_days INT NOT NULL CHECK (duration_days BETWEEN 1 AND 365),
  instructions  VARCHAR(500),
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rx_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
  INDEX idx_rx_patient (patient_id, created_at)
);

CREATE TABLE audit_log (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  actor      VARCHAR(120),
  method     VARCHAR(10),
  path       VARCHAR(300),
  status     INT,
  ip         VARCHAR(60),
  detail     VARCHAR(300),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_audit_time (created_at),
  INDEX idx_audit_actor (actor)
);

-- Live ward occupancy, handy for dashboards
CREATE OR REPLACE VIEW v_ward_occupancy AS
SELECT w.id AS ward_id, w.name AS ward,
       COUNT(b.id) AS total_beds,
       SUM(b.status = 'OCCUPIED') AS occupied,
       SUM(b.status = 'CLEANING') AS cleaning,
       SUM(b.status = 'FREE')     AS free_beds
FROM ward w LEFT JOIN bed b ON b.ward_id = w.id
GROUP BY w.id, w.name;
