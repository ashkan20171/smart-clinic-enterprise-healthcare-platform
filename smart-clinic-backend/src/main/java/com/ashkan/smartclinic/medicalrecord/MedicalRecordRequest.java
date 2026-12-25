package com.ashkan.smartclinic.medicalrecord;
import jakarta.validation.constraints.*;
public record MedicalRecordRequest(@NotNull @Positive Long patientId,@NotNull @Positive Long doctorId,
 @NotBlank @Size(max=2000) String diagnosis,@Size(max=4000) String treatment,@Size(max=4000) String prescription,@Size(max=4000) String notes) {}
