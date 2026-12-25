package com.ashkan.smartclinic.audit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findAllByOrderByOccurredAtDesc(Pageable pageable);
    Page<AuditLog> findByUsernameOrderByOccurredAtDesc(String username, Pageable pageable);
    Page<AuditLog> findByBranchIdOrderByOccurredAtDesc(Long branchId, Pageable pageable);
    Page<AuditLog> findByBranchIdAndUsernameOrderByOccurredAtDesc(Long branchId, String username, Pageable pageable);
    long countByOccurredAtBetween(java.time.Instant from, java.time.Instant to);
    long countByBranchIdAndOccurredAtBetween(Long branchId, java.time.Instant from, java.time.Instant to);
}
