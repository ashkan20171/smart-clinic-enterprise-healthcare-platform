package com.ashkan.smartclinic.audit;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {
    private final AuditLogService service;
    public AuditLogController(AuditLogService service) { this.service = service; }
    @GetMapping public Page<AuditLog> recent(@RequestParam(required = false) String username,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "50") int size, java.security.Principal principal) {
        if (page < 0) throw new IllegalArgumentException("page must be zero or greater");
        if (size < 1 || size > 100) throw new IllegalArgumentException("size must be between 1 and 100");
        return service.recent(username, page, size, principal.getName());
    }
}
