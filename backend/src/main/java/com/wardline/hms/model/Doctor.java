package com.wardline.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Doctor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String fullName;
    @NotBlank private String specialization;
    @ManyToOne(optional = false) @JoinColumn(name = "department_id") private Department department;
    private String phone;
    private String email;
    private boolean active = true;
}
