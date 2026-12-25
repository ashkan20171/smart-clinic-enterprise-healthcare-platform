package com.ashkan.smartclinic.enterprise;
import jakarta.persistence.*;
@Entity @Table(name="clinic_rooms",uniqueConstraints=@UniqueConstraint(name="uk_room_branch_code",columnNames={"branch_id","code"}))
public class ClinicRoom {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="branch_id",nullable=false) private Long branchId;
 @Column(nullable=false,length=80) private String name;
 @Column(nullable=false,length=24) private String code;
 @Column(nullable=false,length=40) private String roomType;
 @Column(nullable=false) private int capacity;
 @Column(nullable=false) private boolean active=true;
 protected ClinicRoom(){}
 public ClinicRoom(Long b,String n,String c,String t,int cap){branchId=b;name=n;code=c;roomType=t;capacity=cap;}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public String getName(){return name;} public String getCode(){return code;} public String getRoomType(){return roomType;} public int getCapacity(){return capacity;} public boolean isActive(){return active;}
 public void update(String n,String c,String t,int cap,boolean a){name=n;code=c;roomType=t;capacity=cap;active=a;}
}
