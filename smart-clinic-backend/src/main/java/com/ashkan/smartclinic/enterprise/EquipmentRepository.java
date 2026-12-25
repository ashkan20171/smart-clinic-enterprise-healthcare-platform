package com.ashkan.smartclinic.enterprise;
import org.springframework.data.jpa.repository.JpaRepository;  import java.util.List;
public interface EquipmentRepository extends JpaRepository<MedicalEquipment,Long>{ List<MedicalEquipment> findByBranchId(Long branchId); List<MedicalEquipment> findByBranchIdAndStatus(Long branchId,String status); }
