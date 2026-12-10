package com.wardline.hms.service;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public AppointmentService(AppointmentRepository a, PatientRepository p, DoctorRepository d) { appointments = a; patients = p; doctors = d; }

    public record Request(Long patientId, Long doctorId, LocalDateTime startsAt, Integer durationMinutes, String reason) {}

    @Transactional
    public Appointment book(Request r) {
        Patient p = patients.findById(r.patientId()).orElseThrow(() -> ApiException.notFound("Patient", r.patientId()));
        if (p.isArchived()) throw new ApiException(HttpStatus.CONFLICT, "This patient record is archived");
        Doctor d = doctors.findById(r.doctorId()).orElseThrow(() -> ApiException.notFound("Doctor", r.doctorId()));
        if (!d.isActive()) throw new ApiException(HttpStatus.CONFLICT, "Doctor is not taking appointments");
        if (r.startsAt() == null || r.startsAt().isBefore(LocalDateTime.now()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Appointment must start in the future");
        int mins = r.durationMinutes() == null ? 30 : r.durationMinutes();
        if (mins < 5 || mins > 240) throw new ApiException(HttpStatus.BAD_REQUEST, "Duration must be 5 to 240 minutes");
        LocalDateTime end = r.startsAt().plusMinutes(mins);
        if (appointments.countOverlaps(d.getId(), r.startsAt(), end) > 0)
            throw new ApiException(HttpStatus.CONFLICT, "Doctor already has an appointment in that slot");
        Appointment a = new Appointment();
        a.setPatient(p); a.setDoctor(d); a.setStartsAt(r.startsAt()); a.setEndsAt(end); a.setReason(r.reason());
        return appointments.save(a);
    }

    @Transactional
    public Appointment setStatus(Long id, Appointment.Status status) {
        Appointment a = appointments.findById(id).orElseThrow(() -> ApiException.notFound("Appointment", id));
        a.setStatus(status);
        return a;
    }
}
