package com.example.hospital.controller;

import com.example.hospital.dto.PatientDTO;
import com.example.hospital.service.PatientService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/patients")
@CrossOrigin
public class PatientController {
    private final PatientService service;
    public PatientController(PatientService service) { this.service = service; }

    @PostMapping public ResponseEntity<PatientDTO> create(@Valid @RequestBody PatientDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }
    @GetMapping public List<PatientDTO> getAll() { return service.getAll(); }
    @GetMapping("/{patientId}") public PatientDTO getById(@PathVariable Integer patientId) { return service.getById(patientId); }
    @PutMapping("/{patientId}") public PatientDTO update(@PathVariable Integer patientId, @Valid @RequestBody PatientDTO dto) {
        return service.update(patientId, dto);
    }
    @DeleteMapping("/{patientId}") public ResponseEntity<Void> delete(@PathVariable Integer patientId) {
        service.delete(patientId); return ResponseEntity.noContent().build();
    }
    @GetMapping("/reports/admissions") public List<PatientDTO> admissions(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return service.byAdmissionDates(start, end);
    }
    @GetMapping("/reports/ailment") public List<PatientDTO> ailment(@RequestParam String ailment) { return service.byAilment(ailment); }
    @GetMapping("/reports/doctor") public List<PatientDTO> doctor(@RequestParam String doctor) { return service.byDoctor(doctor); }
    @GetMapping("/reports/doctor-counts") public Map<String, Long> doctorCounts() { return service.countByDoctor(); }
}
