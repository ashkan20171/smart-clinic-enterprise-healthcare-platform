package com.ashkan.smartclinic.enterprise;
import org.springframework.data.jpa.repository.JpaRepository;  import java.util.List;
public interface RoomRepository extends JpaRepository<ClinicRoom,Long>{ List<ClinicRoom> findByBranchId(Long branchId); boolean existsByBranchIdAndCodeIgnoreCase(Long branchId,String code); }
