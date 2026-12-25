package com.ashkan.smartclinic.accounting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SupplierBillRepository extends JpaRepository<SupplierBill,Long>{
 List<SupplierBill> findByBranchIdOrderByDueDateAsc(Long branchId);
 List<SupplierBill> findAllByOrderByDueDateAsc();
 Optional<SupplierBill> findByIdAndBranchId(Long id,Long branchId);
 boolean existsByBranchIdAndInvoiceNumber(Long branchId,String invoiceNumber);
}
