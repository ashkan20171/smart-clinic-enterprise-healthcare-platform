package com.ashkan.smartclinic.accounting;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public final class AccountingRequests {
 private AccountingRequests(){}
 public record LineRequest(@NotBlank @Size(max=12) String accountCode,@NotNull @DecimalMin("0.00") @Digits(integer=17,fraction=2) BigDecimal debit,@NotNull @DecimalMin("0.00") @Digits(integer=17,fraction=2) BigDecimal credit,@Size(max=180) String memo){}
 public record JournalRequest(@NotNull LocalDate entryDate,@NotBlank @Size(max=240) String description,@Size(max=120) String reference,@NotEmpty @Size(min=2,max=30) List<@Valid LineRequest> lines){}
}
