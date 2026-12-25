package com.ashkan.smartclinic.clinical;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ClinicalReferralRepository extends JpaRepository<ClinicalReferral,Long>{List<ClinicalReferral> findByPatientBranchIdOrderByCreatedAtDesc(Long branchId);List<ClinicalReferral> findByPatientIdOrderByCreatedAtDesc(Long patientId);List<ClinicalReferral> findByToDoctorIdOrderByCreatedAtDesc(Long doctorId);List<ClinicalReferral> findByToDoctorIdAndPatientBranchIdOrderByCreatedAtDesc(Long doctorId,Long branchId);}
