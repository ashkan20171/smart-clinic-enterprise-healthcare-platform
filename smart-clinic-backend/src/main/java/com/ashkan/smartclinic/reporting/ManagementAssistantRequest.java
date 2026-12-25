package com.ashkan.smartclinic.reporting;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ManagementAssistantRequest(
        @NotBlank @Size(min = 3, max = 500) String question) { }
