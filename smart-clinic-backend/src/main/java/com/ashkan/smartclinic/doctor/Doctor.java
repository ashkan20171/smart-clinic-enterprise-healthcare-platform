package com.ashkan.smartclinic.doctor;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="doctors")
public class Doctor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String fullName;
 @Column(nullable=false,length=100) private String specialty;
 @Column(nullable=false,unique=true,length=180) private String email;
 @Column(nullable=false,length=30) private String phone;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal consultationFee;
 @Column(nullable=false) private boolean active=true;
 @Column(name="branch_id") private Long branchId;
 protected Doctor(){}
 public Doctor(String n,String s,String e,String p,BigDecimal f,boolean a){fullName=n;specialty=s;email=e;phone=p;consultationFee=f;active=a;}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public void assignBranch(Long id){this.branchId=id;} public String getFullName(){return fullName;} public String getSpecialty(){return specialty;} public String getEmail(){return email;} public String getPhone(){return phone;} public BigDecimal getConsultationFee(){return consultationFee;} public boolean isActive(){return active;}
 public void update(String n,String s,String e,String p,BigDecimal f,boolean a){fullName=n;specialty=s;email=e;phone=p;consultationFee=f;active=a;}
}
