package com.ashkan.smartclinic.reporting;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ReportScheduleRequest(
        @NotBlank @Pattern(regexp = "overview|finance|inventory|doctors|trial-balance|income-statement|balance-sheet") String reportKey,
        @NotNull ReportFrequency frequency
) { }
