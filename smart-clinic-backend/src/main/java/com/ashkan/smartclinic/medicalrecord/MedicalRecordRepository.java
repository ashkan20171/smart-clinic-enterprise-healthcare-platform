package com.ashkan.smartclinic.medicalrecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord,Long> {
 List<MedicalRecord> findByPatientIdOrderByCreatedAtDesc(Long patientId);
 List<MedicalRecord> findByPatient_BranchIdOrderByCreatedAtDesc(Long branchId);
 long countByPatient_BranchId(Long branchId);
 List<MedicalRecord> findByPatientIdAndPatient_BranchIdOrderByCreatedAtDesc(Long patientId,Long branchId);
 Optional<MedicalRecord> findByIdAndPatient_BranchId(Long id,Long branchId);
 List<MedicalRecord> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);
 List<MedicalRecord> findByPatientIdAndDoctorIdOrderByCreatedAtDesc(Long patientId, Long doctorId);
 Optional<MedicalRecord> findByIdAndPatientId(Long id, Long patientId);
 Optional<MedicalRecord> findByIdAndDoctorId(Long id, Long doctorId);
 boolean existsByPatientIdAndDoctorId(Long patientId, Long doctorId);
}
