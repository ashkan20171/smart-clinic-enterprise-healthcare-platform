package com.ashkan.smartclinic.clinical;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface LabResultRepository extends JpaRepository<LabResult,Long>{List<LabResult> findByPatientBranchIdOrderByCreatedAtDesc(Long branchId);List<LabResult> findByPatientIdOrderByCreatedAtDesc(Long patientId);List<LabResult> findByPatientIdAndOrderedByIdOrderByCreatedAtDesc(Long patientId,Long doctorId);List<LabResult> findByOrderedByIdOrderByCreatedAtDesc(Long doctorId);List<LabResult> findByOrderedByIdAndPatientBranchIdOrderByCreatedAtDesc(Long doctorId,Long branchId);}
