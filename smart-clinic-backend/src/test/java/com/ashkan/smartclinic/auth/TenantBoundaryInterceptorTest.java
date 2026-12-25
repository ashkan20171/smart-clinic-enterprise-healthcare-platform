package com.ashkan.smartclinic.auth;

import com.ashkan.smartclinic.security.TenantBoundaryInterceptor;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TenantBoundaryInterceptorTest {
    @AfterEach void clearContext() { SecurityContextHolder.clearContext(); }

    @Test void branchAccountCanUseScopedClinicalBillingAndPharmacyPaths() throws Exception {
        AppUserRepository repository = mock(AppUserRepository.class);
        AppUser branchUser = new AppUser("branch-reception", "encoded", UserRole.RECEPTIONIST);
        branchUser.assignBranch(7L);
        when(repository.findByUsername("branch-reception")).thenReturn(Optional.of(branchUser));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("branch-reception", "n/a", java.util.List.of()));
        TenantBoundaryInterceptor interceptor = new TenantBoundaryInterceptor(repository);

        MockHttpServletRequest allowed = new MockHttpServletRequest("GET", "/api/patients");
        assertTrue(interceptor.preHandle(allowed, new MockHttpServletResponse(), new Object()));
        assertTrue(interceptor.preHandle(new MockHttpServletRequest("GET", "/api/clinical/labs"), new MockHttpServletResponse(), new Object()));
        assertTrue(interceptor.preHandle(new MockHttpServletRequest("GET", "/api/pharmacy/prescriptions"), new MockHttpServletResponse(), new Object()));
        assertTrue(interceptor.preHandle(new MockHttpServletRequest("GET", "/api/pharmacy/medicines"), new MockHttpServletResponse(), new Object()));
        assertTrue(interceptor.preHandle(new MockHttpServletRequest("GET", "/api/billing/invoices"), new MockHttpServletResponse(), new Object()));
        MockHttpServletResponse deniedResponse = new MockHttpServletResponse();
        MockHttpServletRequest denied = new MockHttpServletRequest("GET", "/api/audit-logs");
        assertFalse(interceptor.preHandle(denied, deniedResponse, new Object()));
        assertEquals(HttpServletResponse.SC_FORBIDDEN, deniedResponse.getStatus());
    }

    @Test void unscopedPlatformAdminCanUseGlobalModules() throws Exception {
        AppUserRepository repository = mock(AppUserRepository.class);
        AppUser admin = new AppUser("root", "encoded", UserRole.ADMIN);
        admin.setPlatformAdmin(true);
        when(repository.findByUsername("root")).thenReturn(Optional.of(admin));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("root", "n/a", java.util.List.of()));
        TenantBoundaryInterceptor interceptor = new TenantBoundaryInterceptor(repository);
        assertTrue(interceptor.preHandle(new MockHttpServletRequest("GET", "/api/billing/invoices"), new MockHttpServletResponse(), new Object()));
    }
}
