package com.wardline.hms.repo;

import com.wardline.hms.model.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctorIdAndStartsAtBetweenOrderByStartsAt(Long doctorId, LocalDateTime from, LocalDateTime to);
    List<Appointment> findByPatientIdOrderByStartsAtDesc(Long patientId);
    @Query("select count(a) from Appointment a where a.doctor.id = :doctorId and a.status = com.wardline.hms.model.Appointment.Status.SCHEDULED and a.startsAt < :endsAt and a.endsAt > :startsAt")
    long countOverlaps(@Param("doctorId") Long doctorId, @Param("startsAt") LocalDateTime startsAt, @Param("endsAt") LocalDateTime endsAt);
}
