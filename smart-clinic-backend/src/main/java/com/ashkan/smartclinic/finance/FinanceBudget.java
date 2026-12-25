package com.ashkan.smartclinic.finance;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "finance_budgets", indexes = {
        @Index(name = "idx_finance_budget_branch_period", columnList = "branch_id,period_start,period_end")
})
public class FinanceBudget {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "branch_id") private Long branchId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32) private ExpenseCategory category;
    @Column(name = "period_start", nullable = false) private LocalDate periodStart;
    @Column(name = "period_end", nullable = false) private LocalDate periodEnd;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(length = 240) private String note;
    @Column(nullable = false, length = 120) private String createdBy;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected FinanceBudget() { }
    public FinanceBudget(Long branchId, ExpenseCategory category, LocalDate periodStart, LocalDate periodEnd,
                         BigDecimal amount, String note, String createdBy) {
        this.branchId = branchId; this.category = category; this.periodStart = periodStart;
        this.periodEnd = periodEnd; this.amount = amount; this.note = note; this.createdBy = createdBy;
    }
    public Long getId() { return id; }
    public Long getBranchId() { return branchId; }
    public ExpenseCategory getCategory() { return category; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public BigDecimal getAmount() { return amount; }
    public String getNote() { return note; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
