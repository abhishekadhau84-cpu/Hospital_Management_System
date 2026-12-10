package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin")
public class AdminController {
    public record NewStaff(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 8) String password, @NotNull AppUser.Role role) {}
    public record ArchiveRequest(@NotBlank String reason) {}
    public record ResetPassword(@NotBlank @Size(min = 8) String newPassword) {}
    private final UserRepository users; private final PasswordEncoder enc; private final PatientRepository patients;
    private final AdmissionRepository admissions; private final AuditRepository audit;
    public AdminController(UserRepository u, PasswordEncoder e, PatientRepository p, AdmissionRepository a, AuditRepository au) { users = u; enc = e; patients = p; admissions = a; audit = au; }

    @GetMapping("/users") List<AuthController.UserView> list() { return users.findAll().stream().map(AuthController.UserView::of).toList(); }

    @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED)
    AuthController.UserView create(@Valid @RequestBody NewStaff r) {
        if (r.role() == AppUser.Role.PATIENT) throw new ApiException(HttpStatus.BAD_REQUEST, "Patients sign up on their own");
        if (users.existsByEmailIgnoreCase(r.email())) throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        AppUser u = new AppUser();
        u.setFullName(r.fullName()); u.setEmail(r.email().trim().toLowerCase()); u.setPasswordHash(enc.encode(r.password()));
        u.setRole(r.role()); u.setCreatedAt(LocalDateTime.now());
        return AuthController.UserView.of(users.save(u));
    }

    /** For a user who forgot their password. Give them the new one in person. */
    @PostMapping("/users/{id}/reset-password") @Transactional
    Map<String, String> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPassword r) {
        AppUser u = users.findById(id).orElseThrow(() -> ApiException.notFound("User", id));
        u.setPasswordHash(enc.encode(r.newPassword()));
        return Map.of("status", "Password reset for " + u.getEmail());
    }

    @GetMapping("/patients/archived") List<Patient> archived() { return patients.findByArchivedTrueOrderByFullName(); }

    @PostMapping("/patients/{id}/archive") @Transactional
    Patient archive(@PathVariable Long id, @Valid @RequestBody ArchiveRequest r) {
        Patient p = patients.findById(id).orElseThrow(() -> ApiException.notFound("Patient", id));
        if (admissions.existsByPatientIdAndDischargedAtIsNull(id)) throw new ApiException(HttpStatus.CONFLICT, "Discharge the patient before archiving");
        p.setArchived(true); p.setArchivedAt(LocalDateTime.now()); p.setArchiveReason(r.reason());
        return p;
    }

    @PostMapping("/patients/{id}/restore") @Transactional
    Patient restore(@PathVariable Long id) {
        Patient p = patients.findById(id).orElseThrow(() -> ApiException.notFound("Patient", id));
        p.setArchived(false); p.setArchivedAt(null); p.setArchiveReason(null);
        return p;
    }

    @GetMapping("/audit") List<AuditLog> audit(@RequestParam(defaultValue = "100") int limit) {
        return audit.findAll(PageRequest.of(0, Math.min(Math.max(limit, 1), 500), Sort.by(Sort.Direction.DESC, "id"))).getContent();
    }
}
