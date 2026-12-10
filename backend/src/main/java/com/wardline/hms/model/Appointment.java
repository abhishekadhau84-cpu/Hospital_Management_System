package com.wardline.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Appointment {
    public enum Status { SCHEDULED, COMPLETED, CANCELLED, NO_SHOW }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "patient_id") private Patient patient;
    @ManyToOne(optional = false) @JoinColumn(name = "doctor_id") private Doctor doctor;
    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    @Enumerated(EnumType.STRING) private Status status = Status.SCHEDULED;
    private String reason;
}
