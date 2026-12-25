package com.ashkan.smartclinic.doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface DoctorRepository extends JpaRepository<Doctor,Long> {
 List<Doctor> findByBranchId(Long branchId);
 long countByBranchId(Long branchId);
 List<Doctor> findByBranchIdAndActiveTrue(Long branchId);
 List<Doctor> findByBranchIdAndSpecialtyContainingIgnoreCase(Long branchId,String specialty);
 List<Doctor> findByBranchIdAndSpecialtyContainingIgnoreCaseAndActiveTrue(Long branchId,String specialty);
 boolean existsByEmailIgnoreCase(String e); boolean existsByEmailIgnoreCaseAndIdNot(String e,Long id);
 List<Doctor> findByActiveTrue();
 List<Doctor> findBySpecialtyContainingIgnoreCase(String specialty);
 List<Doctor> findBySpecialtyContainingIgnoreCaseAndActiveTrue(String specialty);
}
