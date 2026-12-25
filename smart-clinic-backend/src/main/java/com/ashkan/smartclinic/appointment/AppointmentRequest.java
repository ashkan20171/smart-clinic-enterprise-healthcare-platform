package com.ashkan.smartclinic.appointment;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public record AppointmentRequest(@NotNull @Positive Long patientId,@NotNull @Positive Long doctorId,
 @NotNull LocalDateTime startAt,@NotNull LocalDateTime endAt,@Size(max=1000) String notes) {}
