package com.ashkan.smartclinic.pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.Instant;
public interface StockMovementRepository extends JpaRepository<StockMovement,Long> {
 List<StockMovement> findAllByOrderByCreatedAtDesc();
 List<StockMovement> findByCreatedAtAfterOrderByCreatedAtAsc(Instant after);
 List<StockMovement> findByMedicineBranchIdAndCreatedAtAfterOrderByCreatedAtAsc(Long branchId, Instant after);
 List<StockMovement> findByMedicineIdOrderByCreatedAtDesc(Long medicineId);
 List<StockMovement> findByMedicineBranchIdOrderByCreatedAtDesc(Long branchId);
 List<StockMovement> findByMedicineIdAndMedicineBranchIdOrderByCreatedAtDesc(Long medicineId, Long branchId);
 long countByMedicineBranchId(Long branchId);
}
