package com.ashkan.smartclinic.finance;

import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.audit.AuditLogService;
import com.ashkan.smartclinic.billing.*;
import com.ashkan.smartclinic.accounting.LedgerService;
import com.ashkan.smartclinic.common.ApiException;
import com.ashkan.smartclinic.enterprise.BranchRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@Transactional
public class FinanceService {
    private final ExpenseRepository expenses;
    private final FinanceBudgetRepository budgets;
    private final PaymentRepository payments;
    private final BillingRepository invoices;
    private final TenantAccessService tenants;
    private final BranchRepository branches;
    private final AuditLogService audit;
    private final LedgerService ledger;

    public FinanceService(ExpenseRepository expenses, FinanceBudgetRepository budgets, PaymentRepository payments,
                          BillingRepository invoices, TenantAccessService tenants, BranchRepository branches,
                          AuditLogService audit, LedgerService ledger) {
        this.expenses = expenses; this.budgets = budgets; this.payments = payments; this.invoices = invoices;
        this.tenants = tenants; this.branches = branches; this.audit = audit; this.ledger = ledger;
    }

    @Transactional(readOnly = true)
    public List<Expense> listExpenses(String username, LocalDate start, LocalDate end) {
        validatePeriod(start, end);
        Long branch = tenants.branchId(username);
        return branch == null
                ? expenses.findByExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(start, end)
                : expenses.findByBranchIdAndExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(branch, start, end);
    }

    public Expense createExpense(String username, FinanceRequests.ExpenseRequest request) {
        Long scope = tenants.branchId(username);
        Long branchId = scope;
        if (scope == null) {
            branchId = request.branchId();
            if (branchId != null && !branches.existsById(branchId))
                throw new ApiException(HttpStatus.BAD_REQUEST, "Branch does not exist");
        }
        if (request.expenseDate().isAfter(LocalDate.now().plusDays(1)))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Expense date cannot be in the future");
        Expense saved = expenses.save(new Expense(branchId, request.category(), request.description().trim(),
                request.amount(), request.expenseDate(), request.method(), clean(request.reference()), username));
        ledger.postExpense(username, saved);
        audit.record(username, "FINANCE_EXPENSE_CREATED", "FINANCE_EXPENSE", "/api/finance/expenses", true);
        return saved;
    }

    public void deleteExpense(String username, Long id) {
        Long branch = tenants.branchId(username);
        Expense expense = (branch == null ? expenses.findById(id) : expenses.findByIdAndBranchId(id, branch))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Expense not found"));
        ledger.reverseSource(username, "EXPENSE", id);
        expenses.delete(expense);
        audit.record(username, "FINANCE_EXPENSE_DELETED", "FINANCE_EXPENSE", "/api/finance/expenses/" + id, true);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listBudgets(String username) {
        Long branch = tenants.branchId(username);
        List<FinanceBudget> rows = branch == null
                ? budgets.findByBranchIdIsNullOrderByPeriodStartDesc()
                : budgets.findByBranchIdOrderByPeriodStartDesc(branch);
        return rows.stream().map(b -> budgetView(b, username)).toList();
    }

    public Map<String, Object> createBudget(String username, FinanceRequests.BudgetRequest request) {
        Long branch = tenants.branchId(username);
        validatePeriod(request.periodStart(), request.periodEnd());
        if (request.periodEnd().isAfter(request.periodStart().plusMonths(12)))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Budget period cannot exceed 12 months");
        FinanceBudget saved = budgets.save(new FinanceBudget(branch, request.category(), request.periodStart(),
                request.periodEnd(), request.amount(), clean(request.note()), username));
        audit.record(username, "FINANCE_BUDGET_CREATED", "FINANCE_BUDGET", "/api/finance/budgets", true);
        return budgetView(saved, username);
    }

    public void deleteBudget(String username, Long id) {
        Long branch = tenants.branchId(username);
        FinanceBudget budget = (branch == null ? budgets.findById(id) : budgets.findByIdAndBranchId(id, branch))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Budget not found"));
        budgets.delete(budget);
        audit.record(username, "FINANCE_BUDGET_DELETED", "FINANCE_BUDGET", "/api/finance/budgets/" + id, true);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> overview(String username, LocalDate start, LocalDate end) {
        validatePeriod(start, end);
        Long branch = tenants.branchId(username);
        Instant from = start.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        BigDecimal revenue = branch == null ? payments.collectedBetween(from, to) : payments.collectedBetweenForBranch(branch, from, to);
        BigDecimal expense = branch == null ? expenses.sumBetween(start, end) : expenses.sumBetweenForBranch(branch, start, end);
        BigDecimal outstanding = branch == null ? invoices.outstanding() : invoices.outstandingForBranch(branch);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("periodStart", start); result.put("periodEnd", end);
        result.put("cashCollected", money(revenue)); result.put("expenses", money(expense));
        result.put("operatingCashResult", money(revenue.subtract(expense)));
        result.put("outstandingReceivables", money(outstanding));
        result.put("scope", branch == null ? "ORGANIZATION" : "BRANCH");
        result.put("cashBasis", true);
        result.put("categoryBreakdown", categoryBreakdown(branch, start, end));
        result.put("cashflow", cashflow(username, 6));
        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> cashflow(String username, int months) {
        if (months < 3 || months > 12) throw new ApiException(HttpStatus.BAD_REQUEST, "Months must be between 3 and 12");
        Long branch = tenants.branchId(username);
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal recentNet = BigDecimal.ZERO; int recentCount = 0;
        for (int i = months - 1; i >= 0; i--) {
            LocalDate month = currentMonth.minusMonths(i);
            LocalDate end = month.with(TemporalAdjusters.lastDayOfMonth());
            Instant from = month.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant to = end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            BigDecimal income = branch == null ? payments.collectedBetween(from, to) : payments.collectedBetweenForBranch(branch, from, to);
            BigDecimal cost = branch == null ? expenses.sumBetween(month, end) : expenses.sumBetweenForBranch(branch, month, end);
            BigDecimal net = income.subtract(cost);
            Map<String, Object> row = new LinkedHashMap<>(); row.put("month", month.toString());
            row.put("income", money(income)); row.put("expenses", money(cost)); row.put("net", money(net));
            rows.add(row);
            if (i <= 2) { recentNet = recentNet.add(net); recentCount++; }
        }
        BigDecimal average = recentCount == 0 ? BigDecimal.ZERO : recentNet.divide(BigDecimal.valueOf(recentCount), 2, RoundingMode.HALF_UP);
        for (int i = 1; i <= 3; i++) {
            LocalDate month = currentMonth.plusMonths(i);
            Map<String, Object> row = new LinkedHashMap<>(); row.put("month", month.toString());
            row.put("income", BigDecimal.ZERO); row.put("expenses", BigDecimal.ZERO);
            row.put("net", average); row.put("forecast", true); rows.add(row);
        }
        return rows;
    }

    private List<Map<String, Object>> categoryBreakdown(Long branch, LocalDate start, LocalDate end) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (ExpenseCategory category : ExpenseCategory.values()) {
            BigDecimal amount = branch == null ? expenses.sumCategoryBetween(category, start, end)
                    : expenses.sumCategoryBetweenForBranch(branch, category, start, end);
            if (amount.signum() > 0) {
                Map<String, Object> item = new LinkedHashMap<>(); item.put("category", category); item.put("amount", money(amount)); result.add(item);
            }
        }
        return result;
    }

    private Map<String, Object> budgetView(FinanceBudget budget, String username) {
        Long branch = tenants.branchId(username);
        BigDecimal actual = branch == null
                ? expenses.sumCategoryBetween(budget.getCategory(), budget.getPeriodStart(), budget.getPeriodEnd())
                : expenses.sumCategoryBetweenForBranch(branch, budget.getCategory(), budget.getPeriodStart(), budget.getPeriodEnd());
        BigDecimal percent = budget.getAmount().signum() == 0 ? BigDecimal.ZERO
                : actual.multiply(BigDecimal.valueOf(100)).divide(budget.getAmount(), 1, RoundingMode.HALF_UP);
        Map<String, Object> result = new LinkedHashMap<>(); result.put("id", budget.getId());
        result.put("branchId", budget.getBranchId()); result.put("category", budget.getCategory());
        result.put("periodStart", budget.getPeriodStart()); result.put("periodEnd", budget.getPeriodEnd());
        result.put("budgetAmount", budget.getAmount()); result.put("actualAmount", money(actual));
        result.put("remainingAmount", money(budget.getAmount().subtract(actual)));
        result.put("usedPercent", percent); result.put("overBudget", actual.compareTo(budget.getAmount()) > 0);
        result.put("note", budget.getNote()); return result;
    }

    private void validatePeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid date range");
        if (end.isAfter(start.plusYears(2))) throw new ApiException(HttpStatus.BAD_REQUEST, "Date range cannot exceed 2 years");
    }
    private BigDecimal money(BigDecimal value) { return value == null ? BigDecimal.ZERO.setScale(2) : value.setScale(2, RoundingMode.HALF_UP); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
