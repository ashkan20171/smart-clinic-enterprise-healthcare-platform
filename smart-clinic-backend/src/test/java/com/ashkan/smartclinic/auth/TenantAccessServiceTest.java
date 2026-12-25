package com.ashkan.smartclinic.auth;

import com.ashkan.smartclinic.common.ApiException;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TenantAccessServiceTest {
    @Test void branchUserReceivesOnlyItsAssignedBranch() {
        AppUserRepository repository = mock(AppUserRepository.class);
        AppUser user = new AppUser("branch-user", "encoded", UserRole.RECEPTIONIST);
        user.assignBranch(42L);
        when(repository.findByUsername("branch-user")).thenReturn(Optional.of(user));
        TenantAccessService service = new TenantAccessService(repository);
        assertEquals(42L, service.branchId("branch-user"));
        assertDoesNotThrow(() -> service.requireBranch("branch-user", 42L));
        assertEquals(404, assertThrows(ApiException.class, () -> service.requireBranch("branch-user", 99L)).getStatus().value());
    }

    @Test void onlyUnscopedAdministratorCanHaveGlobalScope() {
        AppUserRepository repository = mock(AppUserRepository.class);
        AppUser admin = new AppUser("platform-admin", "encoded", UserRole.ADMIN);
        admin.setPlatformAdmin(true);
        AppUser unassigned = new AppUser("unassigned", "encoded", UserRole.DOCTOR);
        AppUser ordinaryAdmin = new AppUser("ordinary-admin", "encoded", UserRole.ADMIN);
        when(repository.findByUsername("platform-admin")).thenReturn(Optional.of(admin));
        when(repository.findByUsername("unassigned")).thenReturn(Optional.of(unassigned));
        when(repository.findByUsername("ordinary-admin")).thenReturn(Optional.of(ordinaryAdmin));
        TenantAccessService service = new TenantAccessService(repository);
        assertNull(service.branchId("platform-admin"));
        assertEquals(403, assertThrows(ApiException.class, () -> service.branchId("unassigned")).getStatus().value());
        assertEquals(403, assertThrows(ApiException.class, () -> service.branchId("ordinary-admin")).getStatus().value());
    }
}
