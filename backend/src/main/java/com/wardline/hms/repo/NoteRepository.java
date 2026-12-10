package com.wardline.hms.repo;

import com.wardline.hms.model.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<ClinicalNote, Long> {
    List<ClinicalNote> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
