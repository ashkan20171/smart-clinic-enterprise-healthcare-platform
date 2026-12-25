package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.audit.AuditLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class ManagementAssistantServiceTest {
    @Test
    void blocksQuestionsContainingContactOrPatientReferencesBeforeLoadingData() {
        AnalyticsInsightsService analytics = mock(AnalyticsInsightsService.class);
        ReportSummaryService reports = mock(ReportSummaryService.class);
        AuditLogService audit = mock(AuditLogService.class);
        ManagementAssistantService service = new ManagementAssistantService(
                analytics, reports, new ObjectMapper(), audit, "", "gpt-6.3-astra",
                "https://api.openai.com/v1/responses", false);

        assertThrows(ResponseStatusException.class,
                () -> service.ask("branch-admin", "پرونده بیمار با شناسه 123456789 را بررسی کن"));
        assertThrows(ResponseStatusException.class,
                () -> service.ask("branch-admin", "contact test@example.com for clinic report"));
        verifyNoInteractions(analytics, reports, audit);
    }

    @Test
    void rejectsQuestionsOutsideLengthLimits() {
        ManagementAssistantService service = new ManagementAssistantService(
                mock(AnalyticsInsightsService.class), mock(ReportSummaryService.class), new ObjectMapper(),
                mock(AuditLogService.class), "", "gpt-6.3-astra", "https://api.openai.com/v1/responses", false);
        assertThrows(ResponseStatusException.class, () -> service.ask("branch-admin", "x"));
    }
}
