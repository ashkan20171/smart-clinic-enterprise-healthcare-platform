package com.ashkan.smartclinic.patient;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="patients", indexes=@Index(name="idx_patient_name",columnList="full_name"))
public class Patient {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="full_name",nullable=false,length=120) private String fullName;
 @Column(nullable=false,unique=true,length=180) private String email;
 @Column(nullable=false,length=30) private String phone;
 @Column(name="branch_id") private Long branchId;
 private LocalDate birthDate;
 @Column(length=20) private String gender;
 @Column(length=500) private String address;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected Patient() {}
 public Patient(String fullName,String email,String phone,LocalDate birthDate,String gender,String address) { this.fullName=fullName; this.email=email; this.phone=phone; this.birthDate=birthDate; this.gender=gender; this.address=address; }
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public void assignBranch(Long id){this.branchId=id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPhone(){return phone;} public LocalDate getBirthDate(){return birthDate;} public String getGender(){return gender;} public String getAddress(){return address;} public Instant getCreatedAt(){return createdAt;}
 public void update(String n,String e,String p,LocalDate b,String g,String a){fullName=n;email=e;phone=p;birthDate=b;gender=g;address=a;}
}
