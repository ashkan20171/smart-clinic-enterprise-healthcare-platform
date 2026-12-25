package com.ashkan.smartclinic.patient;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record PatientRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=180) String email,
 @NotBlank @Size(max=30) String phone,@Past LocalDate birthDate,@Size(max=20) String gender,@Size(max=500) String address,Long branchId) {}
