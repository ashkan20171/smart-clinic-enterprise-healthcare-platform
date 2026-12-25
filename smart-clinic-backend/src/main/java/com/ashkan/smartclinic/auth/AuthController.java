package com.ashkan.smartclinic.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service) { this.service = service; }
    @PostMapping("/auth/login") public AuthResponse login(@Valid @RequestBody LoginRequest request) { return service.login(request); }
    @GetMapping("/auth/me") public Map<String, Object> me(Authentication authentication) {
        String role = authentication.getAuthorities().stream().findFirst().map(a -> a.getAuthority()).orElse("UNKNOWN");
        AppUser user = service.currentUser(authentication.getName());
        Map<String,Object> result = new java.util.LinkedHashMap<>(); result.put("username", authentication.getName()); result.put("role", role); result.put("branchId", user.getBranchId()); result.put("platformAdmin", user.isPlatformAdmin()); return result;
    }
    @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED)
    public UserSummary create(@Valid @RequestBody RegisterUserRequest request) { return service.createUser(request); }
    @GetMapping("/users") public List<UserSummary> users() { return service.users(); }
    @PutMapping("/users/{id}/profile") public UserSummary assignProfile(@PathVariable Long id, @Valid @RequestBody ProfileAssignmentRequest request) { return service.assignProfile(id, request); }
    @PutMapping("/users/{id}/branch") public UserSummary assignBranch(@PathVariable Long id, @RequestBody Map<String, Long> body) { return service.assignBranch(id, body.get("branchId")); }
    @PatchMapping("/users/{id}/enabled") public UserSummary setEnabled(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        Boolean enabled = body.get("enabled");
        if (enabled == null) throw new IllegalArgumentException("enabled is required");
        return service.setEnabled(id, enabled);
    }
}
