package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/patients")
public class PatientController {
    private final PatientRepository repo;
    private final AppointmentRepository appointments;
    private final BillRepository bills;
    private final AdmissionRepository admissions;
    public PatientController(PatientRepository r, AppointmentRepository a, BillRepository b, AdmissionRepository ad) { repo = r; appointments = a; bills = b; admissions = ad; }

    @GetMapping List<Patient> list(@RequestParam(required = false) String q) {
        return q == null || q.isBlank() ? repo.findByArchivedFalseOrderByFullName() : repo.findByArchivedFalseAndFullNameContainingIgnoreCaseOrderByFullName(q.trim());
    }
    @GetMapping("/{id}") Patient get(@PathVariable Long id) { return repo.findById(id).orElseThrow(() -> ApiException.notFound("Patient", id)); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) Patient create(@Valid @RequestBody Patient p) {
        p.setId(null); p.setArchived(false); p.setArchivedAt(null); p.setArchiveReason(null);
        p.setMrn("MRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setCreatedAt(LocalDateTime.now());
        return repo.save(p);
    }
    @PutMapping("/{id}") Patient update(@PathVariable Long id, @Valid @RequestBody Patient in) {
        Patient p = get(id);
        p.setFullName(in.getFullName()); p.setDateOfBirth(in.getDateOfBirth()); p.setGender(in.getGender());
        p.setPhone(in.getPhone()); p.setAddress(in.getAddress()); p.setBloodGroup(in.getBloodGroup());
        p.setEmergencyContact(in.getEmergencyContact()); p.setAllergies(in.getAllergies());
        return repo.save(p);
    }
    @GetMapping("/{id}/appointments") List<Appointment> appts(@PathVariable Long id) { return appointments.findByPatientIdOrderByStartsAtDesc(id); }
    @GetMapping("/{id}/admissions") List<Admission> admissions(@PathVariable Long id) { return admissions.findByPatientIdOrderByAdmittedAtDesc(id); }
    @GetMapping("/{id}/bills") List<Bill> bills(@PathVariable Long id) { return bills.findByPatientIdOrderByIssuedAtDesc(id); }
}
