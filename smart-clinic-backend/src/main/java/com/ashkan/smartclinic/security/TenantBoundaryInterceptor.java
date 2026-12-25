package com.ashkan.smartclinic.security;

import com.ashkan.smartclinic.auth.AppUser;
import com.ashkan.smartclinic.auth.AppUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.Set;

/** Fail-closed boundary for modules that still lack branch-aware query enforcement. */
@Component
public class TenantBoundaryInterceptor implements HandlerInterceptor {
    private static final Set<String> BRANCH_SCOPED_PATHS = Set.of(
        "/api/patients", "/api/doctors", "/api/appointments", "/api/medical-records",
        "/api/auth/me", "/api/profile/me", "/api/clinical", "/api/pharmacy", "/api/billing", "/api/reports"
    );
    private final AppUserRepository users;
    public TenantBoundaryInterceptor(AppUserRepository users) { this.users=users; }

    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) return true;
        AppUser user = users.findByUsername(authentication.getName()).orElse(null);
        if (user == null) return true;
        boolean platformAdmin = user.isPlatformAdmin() && user.getRole().name().equals("ADMIN") && user.getBranchId() == null;
        if (platformAdmin) return true;
        String path = request.getRequestURI();
        if (user.getBranchId() == null || !isAllowedBranchPath(path)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":403,\"error\":\"Branch scope required\",\"message\":\"This module is not yet enabled for branch-scoped accounts or the account has no assigned branch.\"}");
            return false;
        }
        return true;
    }
    private boolean isAllowedBranchPath(String path) {
        return BRANCH_SCOPED_PATHS.stream().anyMatch(base -> path.equals(base) || path.startsWith(base + "/"));
    }
}
