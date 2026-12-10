package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.security.JwtService;
import com.wardline.hms.security.LoginGuard;
import com.wardline.hms.service.ApiException;
import com.wardline.hms.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 8, message = "must be at least 8 characters") String password,
                                  @NotNull @Past LocalDate dateOfBirth, @NotNull Patient.Gender gender, String phone) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record ChangePassword(@NotBlank String currentPassword, @NotBlank @Size(min = 8, message = "must be at least 8 characters") String newPassword) {}
    public record UserView(Long id, String fullName, String email, String role, Long patientId) {
        static UserView of(AppUser u) { return new UserView(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.getPatient() == null ? null : u.getPatient().getId()); }
    }
    public record AuthResponse(String token, UserView user) {}

    private final UserRepository users; private final PatientRepository patients; private final PasswordEncoder enc;
    private final JwtService jwt; private final LoginGuard guard; private final AuditService audit;
    public AuthController(UserRepository u, PatientRepository p, PasswordEncoder e, JwtService j, LoginGuard g, AuditService a) { users = u; patients = p; enc = e; jwt = j; guard = g; audit = a; }

    /** Public sign up always creates a PATIENT account and a patient record. Staff accounts are created by an admin. */
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) @Transactional
    public AuthResponse register(@Valid @RequestBody RegisterRequest r, HttpServletRequest req) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        Patient p = new Patient();
        p.setMrn("MRN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setFullName(r.fullName().trim()); p.setDateOfBirth(r.dateOfBirth()); p.setGender(r.gender()); p.setPhone(r.phone()); p.setCreatedAt(LocalDateTime.now());
        patients.save(p);
        AppUser u = new AppUser();
        u.setFullName(p.getFullName()); u.setEmail(email); u.setPasswordHash(enc.encode(r.password()));
        u.setRole(AppUser.Role.PATIENT); u.setPatient(p); u.setCreatedAt(LocalDateTime.now());
        users.save(u);
        audit.record(email, "POST", "/api/auth/register", 201, req.getRemoteAddr(), "patient signed up");
        return new AuthResponse(jwt.issue(u), UserView.of(u));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest r, HttpServletRequest req) {
        String email = r.email().trim();
        if (guard.isLocked(email)) {
            audit.record(email, "POST", "/api/auth/login", 429, req.getRemoteAddr(), "locked out");
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many wrong passwords. Try again in 15 minutes.");
        }
        AppUser u = users.findByEmailIgnoreCase(email).orElse(null);
        if (u == null || !enc.matches(r.password(), u.getPasswordHash())) {
            guard.fail(email);
            audit.record(email, "POST", "/api/auth/login", 401, req.getRemoteAddr(), "wrong email or password");
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        guard.ok(email);
        audit.record(u.getEmail(), "POST", "/api/auth/login", 200, req.getRemoteAddr(), "signed in");
        return new AuthResponse(jwt.issue(u), UserView.of(u));
    }

    @GetMapping("/me")
    public UserView me(Authentication auth) {
        return UserView.of(users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found")));
    }

    @PostMapping("/change-password") @Transactional
    public Map<String, String> changePassword(Authentication auth, @Valid @RequestBody ChangePassword r) {
        AppUser u = users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
        if (!enc.matches(r.currentPassword(), u.getPasswordHash())) throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is wrong");
        u.setPasswordHash(enc.encode(r.newPassword()));
        return Map.of("status", "Password changed");
    }
}
