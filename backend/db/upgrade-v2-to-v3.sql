-- Run this ONLY if you already have a database from the previous version (login but no audit log).
-- New installs use schema.sql and do not need it.
USE hms;
ALTER TABLE patient
  ADD COLUMN archived BOOLEAN NOT NULL DEFAULT FALSE,
  ADD COLUMN archived_at DATETIME NULL,
  ADD COLUMN archive_reason VARCHAR(255) NULL;

CREATE TABLE clinical_note (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, patient_id BIGINT NOT NULL, author VARCHAR(120) NOT NULL,
  note VARCHAR(2000) NOT NULL, created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_note_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
  INDEX idx_note_patient (patient_id, created_at));

CREATE TABLE prescription (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, patient_id BIGINT NOT NULL, prescriber VARCHAR(120) NOT NULL,
  drug VARCHAR(120) NOT NULL, dose VARCHAR(60) NOT NULL, frequency VARCHAR(60) NOT NULL,
  duration_days INT NOT NULL CHECK (duration_days BETWEEN 1 AND 365), instructions VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rx_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
  INDEX idx_rx_patient (patient_id, created_at));

CREATE TABLE audit_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, actor VARCHAR(120), method VARCHAR(10), path VARCHAR(300),
  status INT, ip VARCHAR(60), detail VARCHAR(300), created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_audit_time (created_at), INDEX idx_audit_actor (actor));
