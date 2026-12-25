package com.ashkan.smartclinic.patient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PatientRepository extends JpaRepository<Patient,Long> {
 List<Patient> findByBranchId(Long branchId);
 long countByBranchId(Long branchId);
 @org.springframework.data.jpa.repository.Query("select p from Patient p where p.branchId=:branchId and (lower(p.fullName) like lower(concat('%',:q,'%')) or p.phone like concat('%',:q,'%'))")
 List<Patient> searchInBranch(@org.springframework.data.repository.query.Param("branchId") Long branchId,@org.springframework.data.repository.query.Param("q") String q);
 boolean existsByEmailIgnoreCase(String email);
 boolean existsByEmailIgnoreCaseAndIdNot(String email,Long id);
 List<Patient> findByFullNameContainingIgnoreCaseOrPhoneContaining(String name,String phone);
}
