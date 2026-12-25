package com.ashkan.smartclinic.reporting;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface ReportScheduleRepository extends JpaRepository<ReportSchedule, Long> {
    List<ReportSchedule> findTop50ByEnabledTrueAndNextRunAtLessThanEqualOrderByNextRunAtAsc(Instant now);
    List<ReportSchedule> findByOwnerUsernameOrderByCreatedAtDesc(String username);
    List<ReportSchedule> findByBranchIdOrderByCreatedAtDesc(Long branchId);
}
