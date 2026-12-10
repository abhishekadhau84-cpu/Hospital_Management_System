package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/bills")
public class BillController {
    private final BillRepository bills;
    private final PatientRepository patients;
    private final AdmissionRepository admissions;
    public BillController(BillRepository b, PatientRepository p, AdmissionRepository a) { bills = b; patients = p; admissions = a; }

    public record Request(Long patientId, Long admissionId, String description, BigDecimal amount) {}

    @PostMapping @ResponseStatus(HttpStatus.CREATED) Bill create(@RequestBody Request r) {
        if (r.amount() == null || r.amount().signum() < 0) throw new ApiException(HttpStatus.BAD_REQUEST, "Amount must be zero or more");
        Bill b = new Bill();
        b.setPatient(patients.findById(r.patientId()).orElseThrow(() -> ApiException.notFound("Patient", r.patientId())));
        if (r.admissionId() != null) b.setAdmission(admissions.findById(r.admissionId()).orElseThrow(() -> ApiException.notFound("Admission", r.admissionId())));
        b.setDescription(r.description()); b.setAmount(r.amount()); b.setIssuedAt(LocalDateTime.now());
        return bills.save(b);
    }
    @PostMapping("/{id}/pay") Bill pay(@PathVariable Long id) {
        Bill b = bills.findById(id).orElseThrow(() -> ApiException.notFound("Bill", id));
        if (b.getStatus() == Bill.Status.PAID) throw new ApiException(HttpStatus.CONFLICT, "Bill already paid");
        b.setStatus(Bill.Status.PAID); return bills.save(b);
    }
}
