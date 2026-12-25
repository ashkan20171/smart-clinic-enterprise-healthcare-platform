package com.ashkan.smartclinic.doctor;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record DoctorRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Size(max=100) String specialty,
 @NotBlank @Email @Size(max=180) String email,@NotBlank @Size(max=30) String phone,
 @NotNull @DecimalMin("0.0") @Digits(integer=10,fraction=2) BigDecimal consultationFee,boolean active,Long branchId) {}
