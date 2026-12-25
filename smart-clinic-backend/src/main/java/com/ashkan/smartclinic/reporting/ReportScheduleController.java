package com.ashkan.smartclinic.reporting;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports/schedules")
public class ReportScheduleController {
    private final ReportScheduleService service;
    public ReportScheduleController(ReportScheduleService service) { this.service=service; }

    @PostMapping public Map<String,Object> create(@Valid @RequestBody ReportScheduleRequest request, Principal principal) {
        return scheduleView(service.create(request, principal.getName()));
    }
    @GetMapping public List<Map<String,Object>> list(Principal principal) {
        return service.list(principal.getName()).stream().map(this::scheduleView).toList();
    }
    @PatchMapping("/{id}") public ResponseEntity<Void> enabled(@PathVariable Long id, @RequestParam boolean enabled, Principal principal) {
        service.setEnabled(id, enabled, principal.getName()); return ResponseEntity.noContent().build();
    }
    @GetMapping("/{id}/runs") public List<Map<String,Object>> history(@PathVariable Long id, Principal principal) {
        return service.history(id, principal.getName()).stream().map(r -> Map.<String,Object>of(
                "id",r.getId(),"reportKey",r.getReportKey(),"periodStart",r.getPeriodStart(),
                "periodEnd",r.getPeriodEnd(),"status",r.getStatus(),"createdAt",r.getCreatedAt())).toList();
    }
    @GetMapping("/runs/{runId}/download") public ResponseEntity<byte[]> download(@PathVariable Long runId, Principal principal) {
        ReportRun run=service.getRun(runId, principal.getName());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=smart-clinic-report-"+run.getId()+".json")
                .body(run.getPayload().getBytes(StandardCharsets.UTF_8));
    }
    private Map<String,Object> scheduleView(ReportSchedule s) {
        return Map.of("id",s.getId(),"reportKey",s.getReportKey(),"frequency",s.getFrequency(),
                "enabled",s.isEnabled(),"branchId",s.getBranchId()==null?"PLATFORM":s.getBranchId(),
                "nextRunAt",s.getNextRunAt(),"createdAt",s.getCreatedAt());
    }
}
