package com.ashkan.smartclinic.billing;
import com.ashkan.smartclinic.patient.Patient;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="insurance_policies",uniqueConstraints=@UniqueConstraint(name="uk_policy_number",columnNames="policy_number"))
public class InsurancePolicy {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) private Patient patient;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) private InsuranceProvider provider;
 @Column(name="policy_number",nullable=false,length=100) private String policyNumber;
 @Column(nullable=false) private LocalDate validFrom;
 @Column(nullable=false) private LocalDate validTo;
 @Column(nullable=false) private boolean active=true;
 protected InsurancePolicy(){}
 public InsurancePolicy(Patient p,InsuranceProvider i,String n,LocalDate f,LocalDate t){patient=p;provider=i;policyNumber=n;validFrom=f;validTo=t;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public InsuranceProvider getProvider(){return provider;} public String getPolicyNumber(){return policyNumber;} public LocalDate getValidFrom(){return validFrom;} public LocalDate getValidTo(){return validTo;} public boolean isActive(){return active;}
 public boolean validOn(LocalDate d){return active&&provider.isActive()&&!d.isBefore(validFrom)&&!d.isAfter(validTo);}
 public void setActive(boolean a){active=a;}
}