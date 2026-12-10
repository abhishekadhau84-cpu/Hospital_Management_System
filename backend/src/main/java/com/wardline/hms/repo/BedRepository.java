package com.wardline.hms.repo;

import com.wardline.hms.model.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface BedRepository extends JpaRepository<Bed, Long> {
    List<Bed> findByWardIdOrderByLabel(Long wardId);
    interface Occupancy { String getWard(); Long getTotal(); Long getOccupied(); }
    @Query("select b.ward.name as ward, count(b) as total, sum(case when b.status = com.wardline.hms.model.Bed.Status.OCCUPIED then 1 else 0 end) as occupied from Bed b group by b.ward.name")
    List<Occupancy> occupancy();
}
