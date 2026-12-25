package com.ashkan.smartclinic.billing;
import com.ashkan.smartclinic.doctor.Doctor; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.*;
@Entity @Table(name="doctor_settlements",uniqueConstraints=@UniqueConstraint(name="uk_settlement_doctor_period",columnNames={"doctor_id","period_start","period_end"}))
public class DoctorSettlement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) private Doctor doctor;
 @Column(nullable=false) private LocalDate periodStart; @Column(nullable=false) private LocalDate periodEnd;
 @Column(nullable=false,precision=5,scale=2) private BigDecimal sharePercent;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal eligibleRevenue;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal amount;
 @Column(nullable=false) private boolean settled=false; private Instant settledAt;
 protected DoctorSettlement(){}
 public DoctorSettlement(Doctor d,LocalDate s,LocalDate e,BigDecimal p,BigDecimal revenue){doctor=d;periodStart=s;periodEnd=e;sharePercent=p;eligibleRevenue=revenue;amount=revenue.multiply(p).divide(new BigDecimal("100"),2,java.math.RoundingMode.HALF_UP);}
 public Long getId(){return id;} public Doctor getDoctor(){return doctor;} public LocalDate getPeriodStart(){return periodStart;} public LocalDate getPeriodEnd(){return periodEnd;} public BigDecimal getSharePercent(){return sharePercent;} public BigDecimal getEligibleRevenue(){return eligibleRevenue;} public BigDecimal getAmount(){return amount;} public boolean isSettled(){return settled;} public Instant getSettledAt(){return settledAt;} public void settle(){if(!settled){settled=true;settledAt=Instant.now();}}
}