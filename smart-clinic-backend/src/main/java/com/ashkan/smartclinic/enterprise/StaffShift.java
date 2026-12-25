package com.ashkan.smartclinic.enterprise;
import jakarta.persistence.*; import java.time.*;
@Entity @Table(name="staff_shifts",indexes=@Index(name="idx_shift_branch_start",columnList="branch_id,start_at"))
public class StaffShift {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="branch_id",nullable=false) private Long branchId;
 @Column(name="staff_id",nullable=false) private Long staffId;
 @Column(name="start_at",nullable=false) private LocalDateTime startAt;
 @Column(name="end_at",nullable=false) private LocalDateTime endAt;
 @Column(length=300) private String note;
 protected StaffShift(){}
 public StaffShift(Long b,Long s,LocalDateTime start,LocalDateTime end,String note){branchId=b;staffId=s;startAt=start;endAt=end;this.note=note;}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public Long getStaffId(){return staffId;} public LocalDateTime getStartAt(){return startAt;} public LocalDateTime getEndAt(){return endAt;} public String getNote(){return note;}
}
