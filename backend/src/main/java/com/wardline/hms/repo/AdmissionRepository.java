package com.wardline.hms.repo;

import com.wardline.hms.model.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    List<Admission> findByPatientIdOrderByAdmittedAtDesc(Long patientId);
    boolean existsByPatientIdAndDischargedAtIsNull(Long patientId);
    List<Admission> findByDischargedAtIsNullOrderByAdmittedAtDesc();
}
