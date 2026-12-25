package com.ashkan.smartclinic.auth;

import java.time.Instant;

public record UserSummary(Long id, String username, UserRole role, boolean enabled, Long doctorProfileId, Long patientProfileId, Long branchId, boolean platformAdmin, Instant createdAt) {
    public static UserSummary from(AppUser user) {
        return new UserSummary(user.getId(), user.getUsername(), user.getRole(), user.isEnabled(), user.getDoctorProfileId(), user.getPatientProfileId(), user.getBranchId(), user.isPlatformAdmin(), user.getCreatedAt());
    }
}
