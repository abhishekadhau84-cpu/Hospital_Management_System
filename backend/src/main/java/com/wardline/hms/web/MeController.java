package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import com.wardline.hms.service.AppointmentService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** Everything a signed-in patient may do, always limited to their own record. */
@RestController @RequestMapping("/api/me")
public class MeController {
    public record Booking(Long doctorId, LocalDateTime startsAt, Integer durationMinutes, String reason) {}
    private final UserRepository users; private final PatientRepository patients; private final AppointmentRepository appointments;
    private final BillRepository bills; private final PrescriptionRepository rx; private final DoctorRepository doctors; private final AppointmentService service;
    public MeController(UserRepository u, PatientRepository p, AppointmentRepository a, BillRepository b, DoctorRepository d, AppointmentService s, PrescriptionRepository r) {
        rx = r; users = u; patients = p; appointments = a; bills = b; doctors = d; service = s; }

    private Patient mine(Authentication auth) {
        AppUser u = users.findByEmailIgnoreCase(auth.getName()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
        if (u.getPatient() == null) throw new ApiException(HttpStatus.NOT_FOUND, "This account has no patient record");
        return u.getPatient();
    }

    @GetMapping("/patient") Patient profile(Authentication a) { return mine(a); }

    @PutMapping("/patient") @Transactional Patient update(Authentication a, @RequestBody Patient in) {
        Patient p = mine(a);
        p.setPhone(in.getPhone()); p.setAddress(in.getAddress()); p.setBloodGroup(in.getBloodGroup());
        p.setEmergencyContact(in.getEmergencyContact()); p.setAllergies(in.getAllergies());
        return patients.save(p);
    }
    @GetMapping("/doctors") List<Doctor> doctors() { return doctors.findAll().stream().filter(Doctor::isActive).toList(); }
    @GetMapping("/appointments") List<Appointment> appts(Authentication a) { return appointments.findByPatientIdOrderByStartsAtDesc(mine(a).getId()); }
    @GetMapping("/prescriptions") List<Prescription> prescriptions(Authentication a) { return rx.findByPatientIdOrderByCreatedAtDesc(mine(a).getId()); }
    @GetMapping("/bills") List<Bill> bills(Authentication a) { return bills.findByPatientIdOrderByIssuedAtDesc(mine(a).getId()); }

    @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED)
    Appointment book(Authentication a, @RequestBody Booking b) {
        return service.book(new AppointmentService.Request(mine(a).getId(), b.doctorId(), b.startsAt(), b.durationMinutes(), b.reason()));
    }

    @PatchMapping("/appointments/{id}/cancel") @Transactional
    Appointment cancel(Authentication a, @PathVariable Long id) {
        Appointment ap = appointments.findById(id).orElseThrow(() -> ApiException.notFound("Appointment", id));
        if (!ap.getPatient().getId().equals(mine(a).getId())) throw new ApiException(HttpStatus.FORBIDDEN, "Not your appointment");
        if (ap.getStatus() != Appointment.Status.SCHEDULED) throw new ApiException(HttpStatus.CONFLICT, "Only scheduled appointments can be cancelled");
        ap.setStatus(Appointment.Status.CANCELLED);
        return ap;
    }
}
