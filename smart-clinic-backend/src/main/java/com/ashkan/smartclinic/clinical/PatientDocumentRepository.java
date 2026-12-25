package com.ashkan.smartclinic.clinical;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PatientDocumentRepository extends JpaRepository<PatientDocument,Long>{
 List<PatientDocument> findByPatientIdOrderByCreatedAtDesc(Long patientId);
 List<PatientDocument> findByPatientBranchIdOrderByCreatedAtDesc(Long branchId);
 Optional<PatientDocument> findByIdAndPatientId(Long id,Long patientId);
}
