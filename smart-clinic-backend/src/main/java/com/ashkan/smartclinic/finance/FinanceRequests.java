package com.ashkan.smartclinic.finance;

import com.ashkan.smartclinic.billing.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class FinanceRequests {
    private FinanceRequests() { }
    public record ExpenseRequest(@NotNull ExpenseCategory category, @NotBlank @Size(max = 240) String description,
                                 @NotNull @DecimalMin(value = "0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
                                 @NotNull LocalDate expenseDate, PaymentMethod method,
                                 @Size(max = 120) String reference, Long branchId) { }
    public record BudgetRequest(@NotNull ExpenseCategory category, @NotNull LocalDate periodStart,
                                @NotNull LocalDate periodEnd,
                                @NotNull @DecimalMin(value = "0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
                                @Size(max = 240) String note) { }
}
