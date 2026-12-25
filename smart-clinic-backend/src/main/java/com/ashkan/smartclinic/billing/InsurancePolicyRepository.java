package com.ashkan.smartclinic.billing;
import org.springframework.data.jpa.repository.JpaRepository; import java.time.LocalDate; import java.util.*;
public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy,Long>{
 Optional<InsurancePolicy> findFirstByPatientIdAndActiveTrueAndValidFromLessThanEqualAndValidToGreaterThanEqualOrderByValidToDesc(Long patientId,LocalDate from,LocalDate to);
 List<InsurancePolicy> findByPatientBranchIdOrderByValidToDesc(Long branchId);
}
