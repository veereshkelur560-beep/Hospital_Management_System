CREATE DATABASE IF NOT EXISTS hospital_db;
USE hospital_db;
CREATE TABLE IF NOT EXISTS patients (
  patient_id INT PRIMARY KEY AUTO_INCREMENT,
  patient_name VARCHAR(100) NOT NULL,
  age INT NOT NULL,
  gender VARCHAR(10) NOT NULL,
  admission_date DATE NOT NULL,
  ailment VARCHAR(255) NOT NULL,
  assigned_doctor VARCHAR(100) NOT NULL,
  CONSTRAINT chk_patient_age CHECK (age BETWEEN 0 AND 120)
);
