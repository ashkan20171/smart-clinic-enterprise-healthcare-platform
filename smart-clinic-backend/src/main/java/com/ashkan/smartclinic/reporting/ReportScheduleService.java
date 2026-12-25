package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.accounting.LedgerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;

@Service
public class ReportScheduleService {
    private static final Set<String> SUPPORTED = Set.of("overview", "finance", "inventory", "doctors", "trial-balance", "income-statement", "balance-sheet");
    private final ReportScheduleRepository schedules;
    private final ReportRunRepository runs;
    private final ReportSummaryService reports;
    private final TenantAccessService tenants;
    private final ObjectMapper mapper;
    private final LedgerService ledger;
    private final int retentionDays;

    public ReportScheduleService(ReportScheduleRepository schedules, ReportRunRepository runs,
            ReportSummaryService reports, TenantAccessService tenants, ObjectMapper mapper, LedgerService ledger,
            @Value("${reports.retention-days:90}") int retentionDays) {
        this.schedules=schedules; this.runs=runs; this.reports=reports; this.tenants=tenants; this.mapper=mapper; this.ledger=ledger;
        this.retentionDays = Math.max(7, retentionDays);
    }

    @Transactional
    public ReportSchedule create(ReportScheduleRequest request, String username) {
        Long branchId = tenants.branchId(username);
        if (!SUPPORTED.contains(request.reportKey())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported report type");
        Instant now = Instant.now();
        return schedules.save(new ReportSchedule(username, branchId, request.reportKey(), request.frequency(), nextRun(request.frequency(), now)));
    }

    @Transactional(readOnly = true)
    public List<ReportSchedule> list(String username) {
        Long branchId = tenants.branchId(username);
        if (branchId == null) return schedules.findAll().stream().sorted(Comparator.comparing(ReportSchedule::getCreatedAt).reversed()).toList();
        return schedules.findByBranchIdOrderByCreatedAtDesc(branchId);
    }

    @Transactional
    public void setEnabled(Long id, boolean enabled, String username) {
        ReportSchedule schedule = accessibleSchedule(id, username);
        schedule.setEnabled(enabled);
    }

    @Transactional(readOnly = true)
    public List<ReportRun> history(Long scheduleId, String username) {
        accessibleSchedule(scheduleId, username);
        return runs.findTop50ByScheduleIdOrderByCreatedAtDesc(scheduleId);
    }

    @Transactional(readOnly = true)
    public ReportRun getRun(Long runId, String username) {
        ReportRun run = runs.findById(runId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Long branchId = tenants.branchId(username);
        if (branchId != null && !branchId.equals(run.getBranchId())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return run;
    }

    private ReportSchedule accessibleSchedule(Long id, String username) {
        ReportSchedule schedule = schedules.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Long branchId = tenants.branchId(username);
        if (branchId != null && !branchId.equals(schedule.getBranchId())) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return schedule;
    }

    @Scheduled(fixedDelayString = "${reports.scheduler-delay-ms:60000}")
    @Transactional
    public void processDueSchedules() {
        Instant now = Instant.now();
        for (ReportSchedule schedule : schedules.findTop50ByEnabledTrueAndNextRunAtLessThanEqualOrderByNextRunAtAsc(now)) {
            try {
                LocalDate today = LocalDate.now(ZoneOffset.UTC);
                LocalDate end;
                LocalDate start;
                switch (schedule.getFrequency()) {
                    case DAILY -> { end = today.minusDays(1); start = end; }
                    case WEEKLY -> { end = today.with(DayOfWeek.MONDAY).minusDays(1); start = end.with(DayOfWeek.MONDAY); }
                    case MONTHLY -> { end = today.withDayOfMonth(1).minusDays(1); start = end.withDayOfMonth(1); }
                    default -> throw new IllegalStateException("Unsupported report frequency");
                }
                if (!Objects.equals(tenants.branchId(schedule.getOwnerUsername()), schedule.getBranchId())) {
                    schedule.setEnabled(false);
                    continue;
                }
                Map<String,Object> data = buildReport(schedule.getReportKey(), start, end, schedule.getOwnerUsername());
                String payload = mapper.writeValueAsString(data);
                runs.save(new ReportRun(schedule.getId(), schedule.getBranchId(), schedule.getReportKey(), start, end, payload));
                schedule.advance(nextRun(schedule.getFrequency(), now));
            } catch (Exception ex) {
                // Keep scheduler alive; retry the same schedule on the next scheduler cycle.
                schedule.advance(now.plus(Duration.ofMinutes(15)));
            }
        }
    }

    @Scheduled(cron = "${reports.retention-cron:0 30 3 * * *}", zone = "UTC")
    @Transactional
    public void purgeExpiredSnapshots() {
        runs.deleteByCreatedAtBefore(Instant.now().minus(Duration.ofDays(retentionDays)));
    }

    private Map<String,Object> buildReport(String key, LocalDate start, LocalDate end, String owner) {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("reportKey", key); data.put("periodStart", start); data.put("periodEnd", end);
        data.put("overview", reports.overview(start, end, owner));
        switch (key) {
            case "overview" -> { }
            case "finance" -> data.put("invoices", reports.invoices(start, end, owner).stream().map(i -> Map.of(
                    "invoiceId", i.getId(), "gross", i.getGrossAmount(), "paid", i.getPaidAmount(),
                    "balance", i.getBalance(), "status", i.getStatus().name())).toList());
            case "inventory" -> data.put("medicines", reports.inventory(owner).stream().map(m -> Map.of(
                    "medicineId", m.getId(), "name", m.getName(), "quantity", m.getQuantity(),
                    "reorderLevel", m.getReorderLevel(), "unitPrice", m.getUnitPrice())).toList());
            case "doctors" -> data.put("doctors", reports.doctorPerformance(start, end, owner));
            case "trial-balance" -> data.put("trialBalance", ledger.trialBalance(owner, start, end));
            case "income-statement" -> data.put("incomeStatement", ledger.incomeStatement(owner, start, end));
            case "balance-sheet" -> data.put("balanceSheet", ledger.balanceSheet(owner, end));
            default -> throw new IllegalArgumentException("Unsupported report type");
        }
        return data;
    }

    static Instant nextRun(ReportFrequency frequency, Instant from) {
        ZonedDateTime time = from.atZone(ZoneOffset.UTC);
        ZonedDateTime next = switch (frequency) {
            case DAILY -> time.toLocalDate().plusDays(1).atTime(6,0).atZone(ZoneOffset.UTC);
            case WEEKLY -> time.toLocalDate().with(DayOfWeek.MONDAY).plusWeeks(1).atTime(6,0).atZone(ZoneOffset.UTC);
            case MONTHLY -> time.toLocalDate().withDayOfMonth(1).plusMonths(1).atTime(6,0).atZone(ZoneOffset.UTC);
        };
        return next.toInstant();
    }
}
