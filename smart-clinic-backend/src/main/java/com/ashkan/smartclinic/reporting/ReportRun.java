package com.ashkan.smartclinic.reporting;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "report_runs", indexes = {
        @Index(name = "idx_report_run_schedule_created", columnList = "schedule_id,created_at"),
        @Index(name = "idx_report_run_branch_created", columnList = "branch_id,created_at")
})
public class ReportRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "schedule_id", nullable = false) private Long scheduleId;
    @Column(name = "branch_id") private Long branchId;
    @Column(nullable = false, length = 24) private String reportKey;
    @Column(nullable = false) private LocalDate periodStart;
    @Column(nullable = false) private LocalDate periodEnd;
    @Column(nullable = false, columnDefinition = "text") private String payload;
    @Column(nullable = false, length = 16) private String status = "COMPLETED";
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected ReportRun() { }
    public ReportRun(Long scheduleId, Long branchId, String reportKey, LocalDate start, LocalDate end, String payload) {
        this.scheduleId=scheduleId; this.branchId=branchId; this.reportKey=reportKey;
        this.periodStart=start; this.periodEnd=end; this.payload=payload;
    }
    public Long getId(){return id;} public Long getScheduleId(){return scheduleId;} public Long getBranchId(){return branchId;}
    public String getReportKey(){return reportKey;} public LocalDate getPeriodStart(){return periodStart;}
    public LocalDate getPeriodEnd(){return periodEnd;} public String getPayload(){return payload;}
    public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
}
