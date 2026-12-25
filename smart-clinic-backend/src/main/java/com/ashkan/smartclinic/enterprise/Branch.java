package com.ashkan.smartclinic.enterprise;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="clinic_branches")
public class Branch {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=120) private String name;
 @Column(nullable=false,unique=true,length=30) private String code;
 @Column(length=300) private String address;
 @Column(length=40) private String phone;
 @Column(nullable=false) private boolean active=true;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected Branch(){}
 public Branch(String name,String code,String address,String phone){this.name=name;this.code=code;this.address=address;this.phone=phone;}
 public Long getId(){return id;} public String getName(){return name;} public String getCode(){return code;} public String getAddress(){return address;} public String getPhone(){return phone;} public boolean isActive(){return active;} public Instant getCreatedAt(){return createdAt;}
 public void update(String n,String c,String a,String p,boolean active){name=n;code=c;address=a;phone=p;this.active=active;}
}
