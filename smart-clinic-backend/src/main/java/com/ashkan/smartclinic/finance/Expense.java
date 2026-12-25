package com.ashkan.smartclinic.finance;

import com.ashkan.smartclinic.billing.PaymentMethod;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "finance_expenses", indexes = {
        @Index(name = "idx_finance_expense_branch_date", columnList = "branch_id,expense_date"),
        @Index(name = "idx_finance_expense_date", columnList = "expense_date")
})
public class Expense {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "branch_id") private Long branchId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32) private ExpenseCategory category;
    @Column(nullable = false, length = 240) private String description;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(name = "expense_date", nullable = false) private LocalDate expenseDate;
    @Enumerated(EnumType.STRING) @Column(name = "payment_method", length = 24) private PaymentMethod method;
    @Column(length = 120) private String reference;
    @Column(nullable = false, length = 120) private String createdBy;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();

    protected Expense() { }
    public Expense(Long branchId, ExpenseCategory category, String description, BigDecimal amount,
                   LocalDate expenseDate, PaymentMethod method, String reference, String createdBy) {
        this.branchId = branchId; this.category = category; this.description = description;
        this.amount = amount; this.expenseDate = expenseDate; this.method = method;
        this.reference = reference; this.createdBy = createdBy;
    }
    public Long getId() { return id; }
    public Long getBranchId() { return branchId; }
    public ExpenseCategory getCategory() { return category; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public PaymentMethod getMethod() { return method; }
    public String getReference() { return reference; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
