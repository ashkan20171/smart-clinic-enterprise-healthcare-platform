package com.ashkan.smartclinic.reporting;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "report_schedules", indexes = {
        @Index(name = "idx_report_schedule_due", columnList = "enabled,next_run_at"),
        @Index(name = "idx_report_schedule_branch", columnList = "branch_id")
})
public class ReportSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80) private String ownerUsername;
    @Column(name = "branch_id") private Long branchId;
    @Column(nullable = false, length = 24) private String reportKey;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 12) private ReportFrequency frequency;
    @Column(nullable = false) private boolean enabled = true;
    @Column(name = "next_run_at", nullable = false) private Instant nextRunAt;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    @Column(nullable = false) private Instant updatedAt = Instant.now();

    protected ReportSchedule() { }
    public ReportSchedule(String ownerUsername, Long branchId, String reportKey, ReportFrequency frequency, Instant nextRunAt) {
        this.ownerUsername = ownerUsername; this.branchId = branchId; this.reportKey = reportKey;
        this.frequency = frequency; this.nextRunAt = nextRunAt;
    }
    public Long getId() { return id; }
    public String getOwnerUsername() { return ownerUsername; }
    public Long getBranchId() { return branchId; }
    public String getReportKey() { return reportKey; }
    public ReportFrequency getFrequency() { return frequency; }
    public boolean isEnabled() { return enabled; }
    public Instant getNextRunAt() { return nextRunAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void advance(Instant next) { this.nextRunAt = next; this.updatedAt = Instant.now(); }
    public void setEnabled(boolean enabled) { this.enabled = enabled; this.updatedAt = Instant.now(); }
}
