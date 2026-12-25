package com.ashkan.smartclinic.reporting;

import org.junit.jupiter.api.Test;
import java.time.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportScheduleServiceTest {
    @Test void dailyScheduleRunsAtSixUtcOnFollowingDay() {
        Instant now = Instant.parse("2026-12-24T11:30:00Z");
        assertEquals(Instant.parse("2026-12-25T06:00:00Z"), ReportScheduleService.nextRun(ReportFrequency.DAILY, now));
    }
    @Test void weeklyScheduleRunsNextMondayAtSixUtc() {
        Instant now = Instant.parse("2026-12-24T11:30:00Z");
        assertEquals(Instant.parse("2026-12-28T06:00:00Z"), ReportScheduleService.nextRun(ReportFrequency.WEEKLY, now));
    }
    @Test void monthlyScheduleRunsFirstDayOfNextMonthAtSixUtc() {
        Instant now = Instant.parse("2026-12-24T11:30:00Z");
        assertEquals(Instant.parse("2027-01-01T06:00:00Z"), ReportScheduleService.nextRun(ReportFrequency.MONTHLY, now));
    }
}
