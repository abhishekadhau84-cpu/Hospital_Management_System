package com.wardline.hms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class Ward {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank private String name;
    @ManyToOne(optional = false) @JoinColumn(name = "department_id") private Department department;
    private int capacity;
}
