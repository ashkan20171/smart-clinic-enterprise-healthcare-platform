package com.ashkan.smartclinic.reporting;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.Instant;

public interface ReportRunRepository extends JpaRepository<ReportRun, Long> {
    List<ReportRun> findTop50ByScheduleIdOrderByCreatedAtDesc(Long scheduleId);
    List<ReportRun> findTop100ByBranchIdOrderByCreatedAtDesc(Long branchId);
    long deleteByCreatedAtBefore(Instant cutoff);
}
