package com.ashkan.smartclinic.pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MedicineRepository extends JpaRepository<Medicine,Long> {
 boolean existsBySkuIgnoreCase(String sku);
 boolean existsBySkuIgnoreCaseAndIdNot(String sku,Long id);
 List<Medicine> findAllByOrderByNameAsc();
 List<Medicine> findByBranchIdOrderByNameAsc(Long branchId);
 Optional<Medicine> findByIdAndBranchId(Long id, Long branchId);
 List<Medicine> findByBranchIdAndActiveTrueOrderByNameAsc(Long branchId);
 List<Medicine> findByQuantityLessThanEqualAndActiveTrue(int threshold);
}
