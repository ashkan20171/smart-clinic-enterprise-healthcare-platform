package com.ashkan.smartclinic.enterprise;
import org.springframework.data.jpa.repository.JpaRepository; 
public interface BranchRepository extends JpaRepository<Branch,Long>{ boolean existsByCodeIgnoreCase(String code); java.util.Optional<Branch> findByCodeIgnoreCase(String code); boolean existsByCodeIgnoreCaseAndIdNot(String code,Long id); }
