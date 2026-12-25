package com.ashkan.smartclinic.enterprise;
import org.springframework.data.jpa.repository.JpaRepository;  import java.util.List;
public interface StaffRepository extends JpaRepository<StaffMember,Long>{ List<StaffMember> findByBranchId(Long branchId); boolean existsByBranchIdAndEmailIgnoreCase(Long branchId,String email); }
