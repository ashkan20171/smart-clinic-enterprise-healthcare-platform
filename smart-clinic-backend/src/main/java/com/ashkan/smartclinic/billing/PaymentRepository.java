package com.ashkan.smartclinic.billing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByInvoiceIdOrderByPaidAtDesc(Long invoiceId);
    List<Payment> findByInvoiceAppointmentPatientBranchIdOrderByPaidAtDesc(Long branchId);

    @Query("select coalesce(sum(p.amount),0) from Payment p where p.paidAt>=:from and p.paidAt<:to and p.invoice.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID")
    BigDecimal collectedBetween(@Param("from") Instant from, @Param("to") Instant to);

    @Query("select coalesce(sum(p.amount),0) from Payment p where p.invoice.appointment.patient.branchId=:branchId and p.paidAt>=:from and p.paidAt<:to and p.invoice.status<>com.ashkan.smartclinic.billing.InvoiceStatus.VOID")
    BigDecimal collectedBetweenForBranch(@Param("branchId") Long branchId, @Param("from") Instant from, @Param("to") Instant to);
}
