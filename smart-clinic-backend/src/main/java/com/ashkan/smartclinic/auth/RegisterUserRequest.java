package com.ashkan.smartclinic.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
    @NotBlank @Size(min = 3, max = 80) @Pattern(regexp = "^[a-zA-Z0-9._-]+$") String username,
    @NotBlank @Size(min = 12, max = 72) String password,
    @NotNull UserRole role
) {}
