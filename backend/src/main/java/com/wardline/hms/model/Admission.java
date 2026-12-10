package com.wardline.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Admission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "patient_id") private Patient patient;
    @ManyToOne(optional = false) @JoinColumn(name = "bed_id") private Bed bed;
    @ManyToOne(optional = false) @JoinColumn(name = "doctor_id") private Doctor doctor;
    private LocalDateTime admittedAt;
    private LocalDateTime dischargedAt;
    private String diagnosis;
}
