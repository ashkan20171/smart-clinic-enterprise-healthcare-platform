package com.ashkan.smartclinic.audit;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_created_at", columnList = "occurred_at"),
    @Index(name = "idx_audit_username", columnList = "username"),
    @Index(name = "idx_audit_branch_occurred", columnList = "branch_id,occurred_at")
})
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80) private String username;
    @Column(nullable = false, length = 100) private String action;
    @Column(nullable = false, length = 100) private String resource;
    @Column(name = "request_path", length = 500) private String requestPath;
    @Column(nullable = false) private boolean successful;
    @Column(name = "branch_id") private Long branchId;
    @Column(name = "occurred_at", nullable = false, updatable = false) private Instant occurredAt;

    protected AuditLog() {}
    public AuditLog(String username, String action, String resource, String requestPath, boolean successful, Long branchId) {
        this.username = username; this.action = action; this.resource = resource;
        this.requestPath = requestPath; this.successful = successful; this.branchId = branchId; this.occurredAt = Instant.now();
    }
    @PrePersist void prePersist() { if (occurredAt == null) occurredAt = Instant.now(); }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getAction() { return action; }
    public String getResource() { return resource; }
    public String getRequestPath() { return requestPath; }
    public boolean isSuccessful() { return successful; }
    public Long getBranchId() { return branchId; }
    public Instant getOccurredAt() { return occurredAt; }
}
