package com.ashkan.smartclinic.billing;
import com.ashkan.smartclinic.appointment.Appointment;
import jakarta.persistence.*;
import java.math.BigDecimal; import java.time.*;
@Entity @Table(name="invoices",indexes=@Index(name="idx_invoice_issued",columnList="issued_at"))
public class Invoice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long version;
 @OneToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(nullable=false,unique=true) private Appointment appointment;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal grossAmount;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal discountAmount;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal insuranceCovered;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal patientDue;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal paidAmount=BigDecimal.ZERO;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private InvoiceStatus status=InvoiceStatus.UNPAID;
 @Column(nullable=false,updatable=false) private Instant issuedAt=Instant.now();
 @Column(nullable=false) private LocalDate dueDate;
 protected Invoice(){}
 public Invoice(Appointment a,BigDecimal gross,BigDecimal discount,BigDecimal covered,LocalDate due){appointment=a;grossAmount=gross;discountAmount=discount;insuranceCovered=covered;patientDue=gross.subtract(discount).subtract(covered);dueDate=due;if(patientDue.signum()==0)status=InvoiceStatus.PAID;}
 public Long getId(){return id;} public Appointment getAppointment(){return appointment;} public BigDecimal getGrossAmount(){return grossAmount;} public BigDecimal getDiscountAmount(){return discountAmount;} public BigDecimal getInsuranceCovered(){return insuranceCovered;} public BigDecimal getPatientDue(){return patientDue;} public BigDecimal getPaidAmount(){return paidAmount;} public BigDecimal getBalance(){return patientDue.subtract(paidAmount);} public InvoiceStatus getStatus(){return status;} public Instant getIssuedAt(){return issuedAt;} public LocalDate getDueDate(){return dueDate;}
 public void applyPayment(BigDecimal amount){paidAmount=paidAmount.add(amount);status=paidAmount.compareTo(patientDue)>=0?InvoiceStatus.PAID:InvoiceStatus.PARTIALLY_PAID;}
 public void voidInvoice(){if(paidAmount.signum()>0)throw new IllegalStateException("A paid invoice cannot be voided");status=InvoiceStatus.VOID;}
}