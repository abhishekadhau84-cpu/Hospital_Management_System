package com.wardline.hms.web;

import com.wardline.hms.model.*;
import com.wardline.hms.repo.*;
import com.wardline.hms.service.AdmissionService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class WardController {
    private final WardRepository wards;
    private final BedRepository beds;
    private final AdmissionRepository admissions;
    private final AdmissionService service;
    public WardController(WardRepository w, BedRepository b, AdmissionRepository a, AdmissionService s) { wards = w; beds = b; admissions = a; service = s; }

    @GetMapping("/wards") List<Ward> wards() { return wards.findAll(); }
    @GetMapping("/wards/occupancy") List<BedRepository.Occupancy> occupancy() { return beds.occupancy(); }
    @GetMapping("/wards/{id}/beds") List<Bed> bedBoard(@PathVariable Long id) { return beds.findByWardIdOrderByLabel(id); }
    @PostMapping("/beds/{id}/clean") Bed clean(@PathVariable Long id) { return service.markClean(id); }

    @GetMapping("/admissions/open") List<Admission> open() { return admissions.findByDischargedAtIsNullOrderByAdmittedAtDesc(); }
    @PostMapping("/admissions") @ResponseStatus(HttpStatus.CREATED) Admission admit(@RequestBody AdmissionService.Request r) { return service.admit(r); }
    @PostMapping("/admissions/{id}/discharge") Admission discharge(@PathVariable Long id) { return service.discharge(id); }
}
