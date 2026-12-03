package com.example.hospital.service;

import com.example.hospital.dto.PatientDTO;
import com.example.hospital.entity.Patient;
import com.example.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class PatientServiceImpl implements PatientService {
    private final PatientRepository repository;
    public PatientServiceImpl(PatientRepository repository) { this.repository = repository; }

    public PatientDTO create(PatientDTO dto) {
        validate(dto);
        Patient p = new Patient(); copy(dto, p);
        return toDTO(repository.save(p));
    }
    @Transactional(readOnly = true)
    public List<PatientDTO> getAll() { return repository.findAll().stream().map(this::toDTO).toList(); }
    @Transactional(readOnly = true)
    public PatientDTO getById(Integer id) { return toDTO(find(id)); }
    public PatientDTO update(Integer id, PatientDTO dto) {
        validate(dto); Patient p = find(id); copy(dto, p);
        return toDTO(repository.save(p));
    }
    public void delete(Integer id) { repository.delete(find(id)); }
    @Transactional(readOnly = true)
    public List<PatientDTO> byAdmissionDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) throw new IllegalArgumentException("Provide valid start and end dates.");
        return repository.findByAdmissionDateBetween(start, end).stream().map(this::toDTO).toList();
    }
    @Transactional(readOnly = true)
    public List<PatientDTO> byAilment(String ailment) {
        if (ailment == null || ailment.isBlank()) throw new IllegalArgumentException("Ailment keyword is required.");
        return repository.findByAilmentContainingIgnoreCase(ailment.trim()).stream().map(this::toDTO).toList();
    }
    @Transactional(readOnly = true)
    public List<PatientDTO> byDoctor(String doctor) {
        if (doctor == null || doctor.isBlank()) throw new IllegalArgumentException("Doctor name is required.");
        return repository.findByAssignedDoctorIgnoreCase(doctor.trim()).stream().map(this::toDTO).toList();
    }
    @Transactional(readOnly = true)
    public Map<String, Long> countByDoctor() {
        return repository.findAll().stream().collect(Collectors.groupingBy(Patient::getAssignedDoctor, Collectors.counting()));
    }
    private Patient find(Integer id) { return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id)); }
    private void validate(PatientDTO d) {
        if (d.getAge() == null || d.getAge() < 0 || d.getAge() > 120) throw new IllegalArgumentException("Age must be between 0 and 120.");
        if (blank(d.getPatientName()) || blank(d.getGender()) || blank(d.getAilment()) || blank(d.getAssignedDoctor()) || d.getAdmissionDate() == null)
            throw new IllegalArgumentException("All patient fields are required.");
    }
    private boolean blank(String s) { return s == null || s.isBlank(); }
    private void copy(PatientDTO d, Patient p) {
        p.setPatientName(d.getPatientName().trim()); p.setAge(d.getAge()); p.setGender(d.getGender().trim());
        p.setAdmissionDate(d.getAdmissionDate()); p.setAilment(d.getAilment().trim()); p.setAssignedDoctor(d.getAssignedDoctor().trim());
    }
    private PatientDTO toDTO(Patient p) {
        PatientDTO d = new PatientDTO(); d.setPatientId(p.getPatientId()); d.setPatientName(p.getPatientName());
        d.setAge(p.getAge()); d.setGender(p.getGender()); d.setAdmissionDate(p.getAdmissionDate());
        d.setAilment(p.getAilment()); d.setAssignedDoctor(p.getAssignedDoctor()); return d;
    }
}
