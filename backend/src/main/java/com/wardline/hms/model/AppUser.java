package com.wardline.hms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity @Table(name = "app_user") @Getter @Setter @NoArgsConstructor
public class AppUser {
    public enum Role { ADMIN, DOCTOR, NURSE, RECEPTION, PATIENT }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String fullName;
    @Column(unique = true) private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING) private Role role;
    @ManyToOne @JoinColumn(name = "patient_id") private Patient patient;
    private LocalDateTime createdAt;
}
