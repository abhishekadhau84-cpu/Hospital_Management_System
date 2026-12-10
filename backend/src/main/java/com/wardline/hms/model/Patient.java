package com.wardline.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Patient {
    public enum Gender { MALE, FEMALE, OTHER }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(updatable = false) private String mrn;
    @NotBlank private String fullName;
    @NotNull @Past private LocalDate dateOfBirth;
    @NotNull @Enumerated(EnumType.STRING) private Gender gender;
    private String phone;
    private String address;
    private String bloodGroup;
    private String emergencyContact;
    private String allergies;
    private boolean archived;
    private LocalDateTime archivedAt;
    private String archiveReason;
    @Column(updatable = false) private LocalDateTime createdAt;
}
