package com.wardline.hms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity @Getter @Setter @NoArgsConstructor
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String actor;
    private String method;
    @Column(length = 300) private String path;
    private Integer status;
    private String ip;
    @Column(length = 300) private String detail;
    private LocalDateTime createdAt;
}
