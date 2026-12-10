package com.wardline.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Bed {
    public enum Status { FREE, OCCUPIED, CLEANING }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "ward_id") private Ward ward;
    private String label;
    @Enumerated(EnumType.STRING) private Status status = Status.FREE;
}
