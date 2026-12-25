package com.ashkan.smartclinic.enterprise;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="clinic_staff",uniqueConstraints=@UniqueConstraint(name="uk_staff_branch_email",columnNames={"branch_id","email"}))
public class StaffMember {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="branch_id",nullable=false) private Long branchId;
 @Column(nullable=false,length=120) private String fullName;
 @Column(nullable=false,length=80) private String position;
 @Column(nullable=false,length=180) private String email;
 @Column(length=30) private String phone;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected StaffMember(){}
 public StaffMember(Long branchId,String fullName,String position,String email,String phone){this.branchId=branchId;this.fullName=fullName;this.position=position;this.email=email;this.phone=phone;}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public String getFullName(){return fullName;} public String getPosition(){return position;} public String getEmail(){return email;} public String getPhone(){return phone;} public boolean isActive(){return active;} public Instant getCreatedAt(){return createdAt;}
 public void update(String n,String p,String e,String ph,boolean a){fullName=n;position=p;email=e;phone=ph;active=a;}
}
