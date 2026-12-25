package com.ashkan.smartclinic.audit;
import com.ashkan.smartclinic.auth.TenantAccessService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class AuditLogService {
    private final AuditLogRepository repository;
    private final TenantAccessService tenants;
    public AuditLogService(AuditLogRepository repository, TenantAccessService tenants) { this.repository = repository; this.tenants = tenants; }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String username, String action, String resource, String path, boolean successful) {
        Long branchId = null;
        if (username != null && !username.isBlank() && !"anonymous".equals(username)) {
            try { branchId = tenants.branchId(username); } catch (RuntimeException ignored) { /* auth/system event remains unscoped */ }
        }
        repository.save(new AuditLog(username == null ? "anonymous" : username, action, resource, path, successful, branchId));
    }
    @Transactional(readOnly = true)
    public Page<AuditLog> recent(String username, int page, int size, String requester) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "occurredAt"));
        Long branchId = tenants.branchId(requester);
        if (branchId == null) return username == null || username.isBlank() ? repository.findAllByOrderByOccurredAtDesc(pageable) : repository.findByUsernameOrderByOccurredAtDesc(username, pageable);
        return username == null || username.isBlank() ? repository.findByBranchIdOrderByOccurredAtDesc(branchId, pageable) : repository.findByBranchIdAndUsernameOrderByOccurredAtDesc(branchId, username, pageable);
    }
}
