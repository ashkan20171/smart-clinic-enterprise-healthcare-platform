package com.ashkan.smartclinic.auth;

import java.time.Instant;

public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, String username, UserRole role, Long branchId, boolean platformAdmin) {}
