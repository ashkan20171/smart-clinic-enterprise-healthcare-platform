package com.ashkan.smartclinic.enterprise;
import org.springframework.data.jpa.repository.JpaRepository; import java.time.LocalDateTime; import java.util.List;
public interface ShiftRepository extends JpaRepository<StaffShift,Long>{ List<StaffShift> findByBranchIdAndStartAtBetween(Long branchId,LocalDateTime from,LocalDateTime to); List<StaffShift> findByStaffId(Long staffId); }
