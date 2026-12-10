package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** A full copy of one patient's record as JSON. Staff (admin, doctor) export any patient; a patient exports their own. */
@RestController @RequestMapping("/api")
public class ExportController {
    private final PatientRepository patients; private final AppointmentRepository appts; private final AdmissionRepository adms;
    private final BillRepository bills; private final NoteRepository notes; private final PrescriptionRepository rx; private final UserRepository users;
    public ExportController(PatientRepository p, AppointmentRepository a, AdmissionRepository ad, BillRepository b, NoteRepository n, PrescriptionRepository r, UserRepository u) {
        patients = p; appts = a; adms = ad; bills = b; notes = n; rx = r; users = u; }

    private Map<String, Object> bundle(Patient p, boolean includeNotes) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("exportedAt", LocalDateTime.now()); m.put("patient", p);
        m.put("appointments", appts.findByPatientIdOrderByStartsAtDesc(p.getId()));
        m.put("admissions", adms.findByPatientIdOrderByAdmittedAtDesc(p.getId()));
        m.put("bills", bills.findByPatientIdOrderByIssuedAtDesc(p.getId()));
        m.put("prescriptions", rx.findByPatientIdOrderByCreatedAtDesc(p.getId()));
        if (includeNotes) m.put("clinicalNotes", notes.findByPatientIdOrderByCreatedAtDesc(p.getId()));
        return m;
    }

    @GetMapping("/patients/{id}/export")
    Map<String, Object> exportOne(@PathVariable Long id) { return bundle(patients.findById(id).orElseThrow(() -> ApiException.notFound("Patient", id)), true); }

    @GetMapping("/me/export")
    Map<String, Object> exportMine(Authentication a) {
        AppUser u = users.findByEmailIgnoreCase(a.getName()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
        if (u.getPatient() == null) throw new ApiException(HttpStatus.NOT_FOUND, "This account has no patient record");
        return bundle(u.getPatient(), false);
    }
}
