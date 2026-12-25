package com.ashkan.smartclinic.management;

import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.audit.AuditLogService;
import com.ashkan.smartclinic.reporting.ReportSummaryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class ManagementGoalService {
    private final ManagementGoalRepository goals;
    private final TenantAccessService tenants;
    private final ReportSummaryService reports;
    private final AuditLogService audit;

    public ManagementGoalService(ManagementGoalRepository goals, TenantAccessService tenants,
                                 ReportSummaryService reports, AuditLogService audit) {
        this.goals = goals; this.tenants = tenants; this.reports = reports; this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(String username) {
        Long branchId = tenants.branchId(username);
        List<ManagementGoal> rows = branchId == null
                ? goals.findByBranchIdIsNullOrderByPeriodStartDesc()
                : goals.findByBranchIdOrderByPeriodStartDesc(branchId);
        return rows.stream().map(goal -> view(goal, username)).toList();
    }

    public Map<String, Object> create(String username, ManagementGoalRequest request) {
        Long branchId = tenants.branchId(username);
        validate(request);
        ManagementGoal saved = goals.save(new ManagementGoal(branchId, request.metric(), request.periodStart(),
                request.periodEnd(), request.targetValue(), request.description(), username));
        audit.record(username, "MANAGEMENT_GOAL_CREATED", "MANAGEMENT_GOAL", "/api/management/goals", true);
        return view(saved, username);
    }

    public void delete(String username, Long id) {
        Long branchId = tenants.branchId(username);
        ManagementGoal goal = goals.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!Objects.equals(branchId, goal.getBranchId())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        goals.delete(goal);
        audit.record(username, "MANAGEMENT_GOAL_DELETED", "MANAGEMENT_GOAL", "/api/management/goals/" + id, true);
    }

    private void validate(ManagementGoalRequest request) {
        if (request.periodEnd().isBefore(request.periodStart()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "پایان دوره باید بعد از شروع دوره باشد.");
        if (request.periodEnd().isAfter(request.periodStart().plusMonths(12)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "بازه هدف نمی‌تواند بیش از ۱۲ ماه باشد.");
    }

    private Map<String, Object> view(ManagementGoal goal, String username) {
        // Resolve progress using the current authenticated caller, never the original creator.
        Map<String, Object> overview = reports.overview(goal.getPeriodStart(), goal.getPeriodEnd(), username);
        Object raw = switch (goal.getMetric()) {
            case APPOINTMENTS -> overview.get("appointments");
            case COMPLETED_APPOINTMENTS -> overview.get("completedAppointments");
            case COLLECTED_AMOUNT -> overview.get("collected");
        };
        BigDecimal actual = raw instanceof BigDecimal b ? b : BigDecimal.valueOf(raw instanceof Number n ? n.doubleValue() : 0);
        BigDecimal target = goal.getTargetValue();
        BigDecimal pct = target.signum() == 0 ? BigDecimal.ZERO : actual.multiply(BigDecimal.valueOf(100)).divide(target, 1, RoundingMode.HALF_UP);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", goal.getId()); result.put("branchId", goal.getBranchId()); result.put("metric", goal.getMetric());
        result.put("periodStart", goal.getPeriodStart()); result.put("periodEnd", goal.getPeriodEnd());
        result.put("targetValue", target); result.put("actualValue", actual); result.put("progressPercent", pct);
        result.put("achieved", actual.compareTo(target) >= 0); result.put("description", goal.getDescription());
        result.put("createdAt", goal.getCreatedAt());
        return result;
    }
}
