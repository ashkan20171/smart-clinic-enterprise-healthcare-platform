package com.ashkan.smartclinic.finance;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {
    private final FinanceService service;
    public FinanceController(FinanceService service) { this.service = service; }

    @GetMapping("/overview")
    public Map<String, Object> overview(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                        Principal principal) { return service.overview(principal.getName(), start, end); }
    @GetMapping("/cashflow")
    public List<Map<String, Object>> cashflow(@RequestParam(defaultValue = "6") int months, Principal principal) {
        return service.cashflow(principal.getName(), months);
    }
    @GetMapping("/expenses")
    public List<Expense> expenses(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                  Principal principal) { return service.listExpenses(principal.getName(), start, end); }
    @GetMapping(value = "/expenses.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> expensesCsv(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                               Principal principal) {
        StringBuilder csv = new StringBuilder("date,category,description,amount,method,reference\n");
        for (Expense expense : service.listExpenses(principal.getName(), start, end)) {
            csv.append(expense.getExpenseDate()).append(',').append(expense.getCategory()).append(',')
                    .append(cell(expense.getDescription())).append(',').append(expense.getAmount()).append(',')
                    .append(expense.getMethod() == null ? "" : expense.getMethod()).append(',')
                    .append(cell(expense.getReference())).append('\n');
        }
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=smart-clinic-expenses.csv")
                .body(("\uFEFF" + csv).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private String cell(String value) {
        if (value == null) return "\"\"";
        String safe = value.replaceAll("^[=+@\\-]", "'$0");
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    @PostMapping("/expenses") @ResponseStatus(HttpStatus.CREATED)
    public Expense createExpense(@Valid @RequestBody FinanceRequests.ExpenseRequest request, Principal principal) {
        return service.createExpense(principal.getName(), request);
    }
    @DeleteMapping("/expenses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long id, Principal principal) { service.deleteExpense(principal.getName(), id); }
    @GetMapping("/budgets")
    public List<Map<String, Object>> budgets(Principal principal) { return service.listBudgets(principal.getName()); }
    @PostMapping("/budgets") @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createBudget(@Valid @RequestBody FinanceRequests.BudgetRequest request, Principal principal) {
        return service.createBudget(principal.getName(), request);
    }
    @DeleteMapping("/budgets/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBudget(@PathVariable Long id, Principal principal) { service.deleteBudget(principal.getName(), id); }
}
