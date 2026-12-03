package com.example.hospital.service;

import com.example.hospital.dto.PatientDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface PatientService {
    PatientDTO create(PatientDTO dto);
    List<PatientDTO> getAll();
    PatientDTO getById(Integer id);
    PatientDTO update(Integer id, PatientDTO dto);
    void delete(Integer id);
    List<PatientDTO> byAdmissionDates(LocalDate start, LocalDate end);
    List<PatientDTO> byAilment(String ailment);
    List<PatientDTO> byDoctor(String doctor);
    Map<String, Long> countByDoctor();
}
