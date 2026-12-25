package com.ashkan.smartclinic.management;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/management/goals")
public class ManagementGoalController {
    private final ManagementGoalService service;
    public ManagementGoalController(ManagementGoalService service) { this.service = service; }
    @GetMapping public List<Map<String, Object>> list(Principal principal) { return service.list(principal.getName()); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@Valid @RequestBody ManagementGoalRequest request, Principal principal) {
        return service.create(principal.getName(), request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) { service.delete(principal.getName(), id); }
}
