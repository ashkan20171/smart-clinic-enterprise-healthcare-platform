package com.ashkan.smartclinic.auth;

import com.ashkan.smartclinic.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Resolves tenant scope exclusively from the authenticated account, never from request headers. */
@Service
public class TenantAccessService {
    private final AppUserRepository users;
    public TenantAccessService(AppUserRepository users) { this.users = users; }
    public AppUser user(String username) {
        return users.findByUsername(username).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authenticated user not found"));
    }
    /** Null is reserved for an unscoped platform administrator. */
    public Long branchId(String username) {
        AppUser user = user(username);
        if (user.getBranchId() == null && !(user.isPlatformAdmin() && user.getRole() == UserRole.ADMIN))
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account is not assigned to a clinic branch");
        return user.getBranchId();
    }
    public void requirePlatformAdmin(String username) {
        AppUser account = user(username);
        if (!account.isPlatformAdmin() || account.getRole() != UserRole.ADMIN)
            throw new ApiException(HttpStatus.FORBIDDEN, "Only a platform administrator can change global settings");
    }
    public void requireBranch(String username, Long branchId) {
        Long scope = branchId(username);
        if (scope != null && !scope.equals(branchId)) throw new ApiException(HttpStatus.NOT_FOUND, "Resource not found");
    }
}
