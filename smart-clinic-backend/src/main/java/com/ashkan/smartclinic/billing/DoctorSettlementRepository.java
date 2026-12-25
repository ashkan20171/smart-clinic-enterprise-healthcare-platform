package com.ashkan.smartclinic.billing;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface DoctorSettlementRepository extends JpaRepository<DoctorSettlement,Long>{
 boolean existsByDoctorIdAndPeriodStartAndPeriodEnd(Long doctorId,java.time.LocalDate start,java.time.LocalDate end);
 List<DoctorSettlement> findByDoctorBranchIdOrderByPeriodStartDesc(Long branchId);
 Optional<DoctorSettlement> findByIdAndDoctorBranchId(Long id, Long branchId);
}
