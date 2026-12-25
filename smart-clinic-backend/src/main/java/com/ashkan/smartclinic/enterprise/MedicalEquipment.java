package com.ashkan.smartclinic.enterprise;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="medical_equipment",uniqueConstraints=@UniqueConstraint(name="uk_equipment_branch_asset",columnNames={"branch_id","asset_code"}))
public class MedicalEquipment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="branch_id",nullable=false) private Long branchId;
 @Column(name="room_id") private Long roomId;
 @Column(nullable=false,length=120) private String name;
 @Column(name="asset_code",nullable=false,length=50) private String assetCode;
 @Column(nullable=false,length=30) private String status="AVAILABLE";
 private LocalDate nextMaintenanceDate;
 protected MedicalEquipment(){}
 public MedicalEquipment(Long b,Long r,String n,String code,LocalDate maintenance){branchId=b;roomId=r;name=n;assetCode=code;nextMaintenanceDate=maintenance;}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public Long getRoomId(){return roomId;} public String getName(){return name;} public String getAssetCode(){return assetCode;} public String getStatus(){return status;} public LocalDate getNextMaintenanceDate(){return nextMaintenanceDate;}
 public void update(Long room,String n,String code,String status,LocalDate date){roomId=room;name=n;assetCode=code;this.status=status;nextMaintenanceDate=date;}
}
