package com.ashkan.smartclinic.management;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "management_goals", indexes = {
        @Index(name = "idx_management_goal_branch_period", columnList = "branch_id,period_start,period_end")
})
public class ManagementGoal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "branch_id") private Long branchId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40)
    private GoalMetric metric;
    @Column(nullable = false) private LocalDate periodStart;
    @Column(nullable = false) private LocalDate periodEnd;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal targetValue;
    @Column(length = 240) private String description;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    @Column(nullable = false, length = 120) private String createdBy;

    protected ManagementGoal() { }
    public ManagementGoal(Long branchId, GoalMetric metric, LocalDate periodStart, LocalDate periodEnd,
                          BigDecimal targetValue, String description, String createdBy) {
        this.branchId = branchId; this.metric = metric; this.periodStart = periodStart;
        this.periodEnd = periodEnd; this.targetValue = targetValue; this.description = description;
        this.createdBy = createdBy;
    }
    public Long getId() { return id; }
    public Long getBranchId() { return branchId; }
    public GoalMetric getMetric() { return metric; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public BigDecimal getTargetValue() { return targetValue; }
    public String getDescription() { return description; }
    public Instant getCreatedAt() { return createdAt; }
    public String getCreatedBy() { return createdBy; }
}
