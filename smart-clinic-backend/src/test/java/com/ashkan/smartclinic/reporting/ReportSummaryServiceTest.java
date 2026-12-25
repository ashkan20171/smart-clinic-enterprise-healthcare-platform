package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.appointment.AppointmentRepository;
import com.ashkan.smartclinic.audit.AuditLogRepository;
import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.billing.BillingService;
import com.ashkan.smartclinic.doctor.DoctorRepository;
import com.ashkan.smartclinic.patient.PatientRepository;
import com.ashkan.smartclinic.pharmacy.MedicineRepository;
import com.ashkan.smartclinic.pharmacy.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportSummaryServiceTest {
    @Test
    void overviewUsesAuthenticatedBranchScope() {
        TenantAccessService tenants = mock(TenantAccessService.class);
        PatientRepository patients = mock(PatientRepository.class);
        DoctorRepository doctors = mock(DoctorRepository.class);
        AppointmentRepository appointments = mock(AppointmentRepository.class);
        BillingService billing = mock(BillingService.class);
        MedicineRepository medicines = mock(MedicineRepository.class);
        StockMovementRepository movements = mock(StockMovementRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        when(tenants.branchId("branch-admin")).thenReturn(17L);
        when(patients.countByBranchId(17L)).thenReturn(21L);
        when(doctors.countByBranchId(17L)).thenReturn(4L);
        when(medicines.findByBranchIdOrderByNameAsc(17L)).thenReturn(java.util.List.of());
        when(movements.countByMedicineBranchId(17L)).thenReturn(0L);
        when(billing.report(any(), any(), eq("branch-admin"))).thenReturn(java.util.Map.of("invoiceCount", 0L, "collected", java.math.BigDecimal.ZERO, "outstanding", java.math.BigDecimal.ZERO));

        ReportSummaryService service = new ReportSummaryService(tenants, patients, doctors, appointments,
                billing, medicines, movements, audit);
        var result = service.overview(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 24), "branch-admin");

        assertEquals("BRANCH", result.get("scope"));
        assertEquals(17L, result.get("branchId"));
        assertEquals(21L, result.get("patients"));
        assertEquals(4L, result.get("doctors"));
        verify(patients).countByBranchId(17L);
        verify(patients, never()).count();
        verify(medicines).findByBranchIdOrderByNameAsc(17L);
        verify(medicines, never()).findAllByOrderByNameAsc();
    }

    @Test
    void rejectsReportPeriodsLongerThanTwoYears() {
        ReportSummaryService service = new ReportSummaryService(mock(TenantAccessService.class),
                mock(PatientRepository.class), mock(DoctorRepository.class), mock(AppointmentRepository.class),
                mock(BillingService.class), mock(MedicineRepository.class), mock(StockMovementRepository.class),
                mock(AuditLogRepository.class));
        assertThrows(ResponseStatusException.class, () -> service.overview(
                LocalDate.of(2020, 1, 1), LocalDate.of(2023, 1, 2), "platform-admin"));
    }
}
