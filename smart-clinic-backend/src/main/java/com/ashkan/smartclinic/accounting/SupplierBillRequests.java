package com.ashkan.smartclinic.accounting;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public final class SupplierBillRequests { private SupplierBillRequests(){} 
 public record Create(@NotBlank @Size(max=160) String supplierName,@NotBlank @Size(max=80) String invoiceNumber,@NotBlank @Size(max=12) String expenseAccountCode,@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) BigDecimal amount,@NotNull LocalDate issueDate,@NotNull LocalDate dueDate){}
 public record Pay(@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) BigDecimal amount,@NotBlank String paymentMethod,@Size(max=120) String reference){}
}
