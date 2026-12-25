package com.ashkan.smartclinic.auth;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record ProfileAssignmentRequest(@NotBlank String profileType,@NotNull Long profileId) {}
