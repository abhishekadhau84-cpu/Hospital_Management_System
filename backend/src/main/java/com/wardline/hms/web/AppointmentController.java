package com.wardline.hms.web;

import com.wardline.hms.model.Appointment;
import com.wardline.hms.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService s) { service = s; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) Appointment book(@RequestBody AppointmentService.Request r) { return service.book(r); }
    @PatchMapping("/{id}/status") Appointment status(@PathVariable Long id, @RequestParam Appointment.Status value) { return service.setStatus(id, value); }
}
