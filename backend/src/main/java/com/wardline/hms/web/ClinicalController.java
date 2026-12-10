package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Clinical notes (doctors, nurses, admin) and prescriptions (doctors, admin). Roles are enforced in SecurityConfig. */
@RestController @RequestMapping("/api/patients/{id}")
public class ClinicalController {
    public record NoteRequest(@NotBlank @Size(max = 2000) String note) {}
    public record RxRequest(@NotBlank String drug, @NotBlank String dose, @NotBlank String frequency, @NotNull @Min(1) @Max(365) Integer durationDays, @Size(max = 500) String instructions) {}
    private final PatientRepository patients; private final NoteRepository notes; private final PrescriptionRepository rx; private final UserRepository users;
    public ClinicalController(PatientRepository p, NoteRepository n, PrescriptionRepository r, UserRepository u) { patients = p; notes = n; rx = r; users = u; }

    private Patient patient(Long id) {
        Patient p = patients.findById(id).orElseThrow(() -> ApiException.notFound("Patient", id));
        if (p.isArchived()) throw new ApiException(HttpStatus.CONFLICT, "This patient record is archived");
        return p;
    }
    private String who(Authentication a) { return users.findByEmailIgnoreCase(a.getName()).map(AppUser::getFullName).orElse(a.getName()); }

    @GetMapping("/notes") List<ClinicalNote> notes(@PathVariable Long id) { return notes.findByPatientIdOrderByCreatedAtDesc(id); }

    @PostMapping("/notes") @ResponseStatus(HttpStatus.CREATED)
    ClinicalNote addNote(@PathVariable Long id, @Valid @RequestBody NoteRequest r, Authentication a) {
        ClinicalNote n = new ClinicalNote();
        n.setPatient(patient(id)); n.setAuthor(who(a)); n.setNote(r.note().trim()); n.setCreatedAt(LocalDateTime.now());
        return notes.save(n);
    }

    @GetMapping("/prescriptions") List<Prescription> prescriptions(@PathVariable Long id) { return rx.findByPatientIdOrderByCreatedAtDesc(id); }

    @PostMapping("/prescriptions") @ResponseStatus(HttpStatus.CREATED)
    Prescription addRx(@PathVariable Long id, @Valid @RequestBody RxRequest r, Authentication a) {
        Prescription p = new Prescription();
        p.setPatient(patient(id)); p.setPrescriber(who(a)); p.setDrug(r.drug().trim()); p.setDose(r.dose().trim()); p.setFrequency(r.frequency().trim());
        p.setDurationDays(r.durationDays()); p.setInstructions(r.instructions()); p.setCreatedAt(LocalDateTime.now());
        return rx.save(p);
    }
}
