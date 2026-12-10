package com.wardline.hms.repo;

import com.wardline.hms.model.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditLog, Long> {

}
