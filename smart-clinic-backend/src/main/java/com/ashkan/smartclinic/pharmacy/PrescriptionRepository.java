package com.ashkan.smartclinic.pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PrescriptionRepository extends JpaRepository<Prescription,Long> { List<Prescription> findByPatientBranchIdOrderByCreatedAtDesc(Long branchId); List<Prescription> findAllByOrderByCreatedAtDesc(); List<Prescription> findByPatientIdOrderByCreatedAtDesc(Long patientId); List<Prescription> findByDoctorIdOrderByCreatedAtDesc(Long doctorId); List<Prescription> findByDoctorIdAndPatientBranchIdOrderByCreatedAtDesc(Long doctorId,Long branchId); }
