package com.wardline.hms.service;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdmissionService {
    private final AdmissionRepository admissions;
    private final PatientRepository patients;
    private final BedRepository beds;
    private final DoctorRepository doctors;

    public AdmissionService(AdmissionRepository a, PatientRepository p, BedRepository b, DoctorRepository d) { admissions = a; patients = p; beds = b; doctors = d; }

    public record Request(Long patientId, Long bedId, Long doctorId, String diagnosis) {}

    @Transactional
    public Admission admit(Request r) {
        Patient p = patients.findById(r.patientId()).orElseThrow(() -> ApiException.notFound("Patient", r.patientId()));
        Bed bed = beds.findById(r.bedId()).orElseThrow(() -> ApiException.notFound("Bed", r.bedId()));
        Doctor d = doctors.findById(r.doctorId()).orElseThrow(() -> ApiException.notFound("Doctor", r.doctorId()));
        if (p.isArchived()) throw new ApiException(HttpStatus.CONFLICT, "This patient record is archived");
        if (admissions.existsByPatientIdAndDischargedAtIsNull(p.getId()))
            throw new ApiException(HttpStatus.CONFLICT, "Patient is already admitted");
        if (bed.getStatus() != Bed.Status.FREE)
            throw new ApiException(HttpStatus.CONFLICT, "Bed " + bed.getLabel() + " is " + bed.getStatus());
        bed.setStatus(Bed.Status.OCCUPIED);
        Admission a = new Admission();
        a.setPatient(p); a.setBed(bed); a.setDoctor(d); a.setDiagnosis(r.diagnosis()); a.setAdmittedAt(LocalDateTime.now());
        return admissions.save(a);
    }

    @Transactional
    public Admission discharge(Long id) {
        Admission a = admissions.findById(id).orElseThrow(() -> ApiException.notFound("Admission", id));
        if (a.getDischargedAt() != null) throw new ApiException(HttpStatus.CONFLICT, "Already discharged");
        a.setDischargedAt(LocalDateTime.now());
        a.getBed().setStatus(Bed.Status.CLEANING);   // bed is free only after cleaning is confirmed
        return a;
    }

    @Transactional
    public Bed markClean(Long bedId) {
        Bed b = beds.findById(bedId).orElseThrow(() -> ApiException.notFound("Bed", bedId));
        if (b.getStatus() != Bed.Status.CLEANING) throw new ApiException(HttpStatus.CONFLICT, "Bed is not awaiting cleaning");
        b.setStatus(Bed.Status.FREE);
        return b;
    }
}
