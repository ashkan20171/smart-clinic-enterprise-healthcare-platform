package com.ashkan.smartclinic.billing;
import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.*; import java.math.BigDecimal; import java.util.*;
public interface BillingRepository extends JpaRepository<Invoice,Long> {
 boolean existsByAppointmentId(Long id);
 List<Invoice> findByStatus(InvoiceStatus status);
 List<Invoice> findByAppointmentPatientBranchIdOrderByIssuedAtDesc(Long branchId);
 Optional<Invoice> findByIdAndAppointmentPatientBranchId(Long id, Long branchId);
 @Query("select i from Invoice i where i.issuedAt>=:from and i.issuedAt<:to order by i.issuedAt desc") List<Invoice> issuedBetween(@Param("from") Instant from,@Param("to") Instant to);
 @Query("select i from Invoice i where i.appointment.patient.branchId=:branchId and i.issuedAt>=:from and i.issuedAt<:to order by i.issuedAt desc") List<Invoice> issuedBetweenForBranch(@Param("branchId") Long branchId,@Param("from") Instant from,@Param("to") Instant to);
 @Query("select coalesce(sum(i.paidAmount),0) from Invoice i where i.issuedAt>=:from and i.issuedAt<:to and i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID") BigDecimal collectedBetween(@Param("from") Instant from,@Param("to") Instant to);
 @Query("select coalesce(sum(i.paidAmount),0) from Invoice i where i.appointment.patient.branchId=:branchId and i.issuedAt>=:from and i.issuedAt<:to and i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID") BigDecimal collectedBetweenForBranch(@Param("branchId") Long branchId,@Param("from") Instant from,@Param("to") Instant to);
 @Query("select coalesce(sum(i.patientDue-i.paidAmount),0) from Invoice i where i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID") BigDecimal outstanding();
 @Query("select coalesce(sum(i.patientDue-i.paidAmount),0) from Invoice i where i.appointment.patient.branchId=:branchId and i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID") BigDecimal outstandingForBranch(@Param("branchId") Long branchId);
 @Query("select count(i) from Invoice i where i.issuedAt>=:from and i.issuedAt<:to") long countIssuedBetween(@Param("from") Instant from,@Param("to") Instant to);
 @Query("select count(i) from Invoice i where i.appointment.patient.branchId=:branchId and i.issuedAt>=:from and i.issuedAt<:to") long countIssuedBetweenForBranch(@Param("branchId") Long branchId,@Param("from") Instant from,@Param("to") Instant to);
 @Query("select coalesce(sum(i.patientDue-i.paidAmount),0) from Invoice i where i.issuedAt>=:from and i.issuedAt<:to and i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID") BigDecimal outstandingBetween(@Param("from") Instant from,@Param("to") Instant to);
 @Query("select coalesce(sum(i.patientDue-i.paidAmount),0) from Invoice i where i.appointment.patient.branchId=:branchId and i.issuedAt>=:from and i.issuedAt<:to and i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID") BigDecimal outstandingBetweenForBranch(@Param("branchId") Long branchId,@Param("from") Instant from,@Param("to") Instant to);
 @Query("select coalesce(sum(i.paidAmount),0) from Invoice i where i.appointment.doctor.id=:doctorId and i.appointment.status=com.ashkan.smartclinic.appointment.AppointmentStatus.COMPLETED and i.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID and i.appointment.startAt>=:from and i.appointment.startAt<:to") BigDecimal completedRevenue(@Param("doctorId") Long doctorId,@Param("from") LocalDateTime from,@Param("to") LocalDateTime to);
}
