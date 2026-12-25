package com.ashkan.smartclinic.appointment;
import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull AppointmentStatus status) {}
