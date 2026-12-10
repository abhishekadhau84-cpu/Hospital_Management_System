package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.ApiException;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class DoctorController {
    private final DoctorRepository doctors;
    private final DepartmentRepository departments;
    private final AppointmentRepository appointments;
    public DoctorController(DoctorRepository d, DepartmentRepository dep, AppointmentRepository a) { doctors = d; departments = dep; appointments = a; }

    @GetMapping("/departments") List<Department> departments() { return departments.findAll(); }
    @PostMapping("/departments") @ResponseStatus(HttpStatus.CREATED) Department addDepartment(@Valid @RequestBody Department d) { d.setId(null); return departments.save(d); }

    @GetMapping("/doctors") List<Doctor> list(@RequestParam(required = false) Long departmentId) {
        return departmentId == null ? doctors.findAll() : doctors.findByDepartmentIdAndActiveTrue(departmentId);
    }
    @PostMapping("/doctors") @ResponseStatus(HttpStatus.CREATED) Doctor add(@Valid @RequestBody Doctor d) { d.setId(null); return doctors.save(d); }
    @PatchMapping("/doctors/{id}/active") Doctor setActive(@PathVariable Long id, @RequestParam boolean value) {
        Doctor d = doctors.findById(id).orElseThrow(() -> ApiException.notFound("Doctor", id));
        d.setActive(value); return doctors.save(d);
    }
    @GetMapping("/doctors/{id}/schedule") List<Appointment> schedule(@PathVariable Long id, @RequestParam LocalDate date) {
        return appointments.findByDoctorIdAndStartsAtBetweenOrderByStartsAt(id, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }
}
