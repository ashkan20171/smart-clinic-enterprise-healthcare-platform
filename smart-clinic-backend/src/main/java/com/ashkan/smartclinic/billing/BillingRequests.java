package com.ashkan.smartclinic.billing;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public final class BillingRequests {private BillingRequests(){}
 public record InvoiceRequest(@NotNull Long appointmentId,@NotNull @DecimalMin("0.00") BigDecimal discount,@NotNull LocalDate dueDate){}
 public record PaymentRequest(@NotNull @DecimalMin(value="0.01") BigDecimal amount,@NotNull PaymentMethod method,@Size(max=120) String reference){}
 public record ProviderRequest(@NotBlank @Size(max=140) String name,@NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal coveragePercent){}
 public record PolicyRequest(@NotNull Long patientId,@NotNull Long providerId,@NotBlank @Size(max=100) String policyNumber,@NotNull LocalDate validFrom,@NotNull LocalDate validTo){}
 public record SettlementRequest(@NotNull Long doctorId,@NotNull LocalDate periodStart,@NotNull LocalDate periodEnd,@NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal sharePercent){}
}
