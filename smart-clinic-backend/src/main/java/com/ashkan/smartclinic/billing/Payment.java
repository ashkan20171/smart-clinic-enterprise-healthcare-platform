package com.ashkan.smartclinic.billing;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="payments",indexes=@Index(name="idx_payment_paid_at",columnList="paid_at"))
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) private Invoice invoice;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal amount;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=24) private PaymentMethod method;
 @Column(length=120) private String reference;
 @Column(nullable=false,updatable=false,name="paid_at") private Instant paidAt=Instant.now();
 protected Payment(){} public Payment(Invoice i,BigDecimal a,PaymentMethod m,String r){invoice=i;amount=a;method=m;reference=r;}
 public Long getId(){return id;} public Invoice getInvoice(){return invoice;} public BigDecimal getAmount(){return amount;} public PaymentMethod getMethod(){return method;} public String getReference(){return reference;} public Instant getPaidAt(){return paidAt;}
}