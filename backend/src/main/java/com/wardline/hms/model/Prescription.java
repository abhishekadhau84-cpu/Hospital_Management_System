package com.wardline.hms.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Prescription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(optional = false) @JoinColumn(name = "patient_id") private Patient patient;
    private String prescriber;
    private String drug;
    private String dose;
    private String frequency;
    private Integer durationDays;
    @Column(length = 500) private String instructions;
    private LocalDateTime createdAt;
}
