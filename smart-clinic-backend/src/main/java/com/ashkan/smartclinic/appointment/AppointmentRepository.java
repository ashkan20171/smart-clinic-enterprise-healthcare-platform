package com.ashkan.smartclinic.appointment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
 @Query("select count(a)>0 from Appointment a where a.doctor.id=:doctorId and a.status<>com.ashkan.smartclinic.appointment.AppointmentStatus.CANCELLED and a.startAt<:endAt and a.endAt>:startAt and (:excludeId is null or a.id<>:excludeId)")
 boolean hasDoctorConflict(@Param("doctorId") Long doctorId,@Param("startAt") LocalDateTime startAt,@Param("endAt") LocalDateTime endAt,@Param("excludeId") Long excludeId);
 List<Appointment> findByStartAtBetween(LocalDateTime from,LocalDateTime to);
 List<Appointment> findByPatient_BranchIdAndStartAtBetweenOrderByStartAtAsc(Long branchId,LocalDateTime from,LocalDateTime to);
 List<Appointment> findByPatient_BranchId(Long branchId);
 List<Appointment> findByPatient_BranchIdAndStartAtBetween(Long branchId,LocalDateTime from,LocalDateTime to);
 java.util.Optional<Appointment> findByIdAndPatient_BranchId(Long id,Long branchId);
 long countByStatus(AppointmentStatus status);
 long countByPatient_BranchId(Long branchId);
 long countByPatient_BranchIdAndStatus(Long branchId, AppointmentStatus status);
 long countByPatient_BranchIdAndStartAtBetween(Long branchId, LocalDateTime from, LocalDateTime to);
 long countByStartAtBetween(LocalDateTime from,LocalDateTime to);
 long countByStartAtBetweenAndStatus(LocalDateTime from,LocalDateTime to,AppointmentStatus status);
 long countByPatient_BranchIdAndStartAtBetweenAndStatus(Long branchId,LocalDateTime from,LocalDateTime to,AppointmentStatus status);
 long countByDoctor_IdAndStartAtBetween(Long doctorId,LocalDateTime from,LocalDateTime to);
 long countByDoctor_IdAndPatient_BranchIdAndStartAtBetween(Long doctorId,Long branchId,LocalDateTime from,LocalDateTime to);
 long countByDoctor_IdAndStartAtBetweenAndStatus(Long doctorId,LocalDateTime from,LocalDateTime to,AppointmentStatus status);
 long countByDoctor_IdAndPatient_BranchIdAndStartAtBetweenAndStatus(Long doctorId,Long branchId,LocalDateTime from,LocalDateTime to,AppointmentStatus status);
}
