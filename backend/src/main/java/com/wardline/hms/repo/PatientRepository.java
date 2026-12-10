package com.wardline.hms.repo;

import com.wardline.hms.model.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByFullNameContainingIgnoreCase(String name);
    List<Patient> findByArchivedFalseOrderByFullName();
    List<Patient> findByArchivedFalseAndFullNameContainingIgnoreCaseOrderByFullName(String name);
    List<Patient> findByArchivedTrueOrderByFullName();
}
