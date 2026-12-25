package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.appointment.AppointmentRepository;
import com.ashkan.smartclinic.appointment.AppointmentStatus;
import com.ashkan.smartclinic.audit.AuditLogRepository;
import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.billing.BillingService;
import com.ashkan.smartclinic.doctor.DoctorRepository;
import com.ashkan.smartclinic.patient.PatientRepository;
import com.ashkan.smartclinic.pharmacy.Medicine;
import com.ashkan.smartclinic.pharmacy.MedicineRepository;
import com.ashkan.smartclinic.pharmacy.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportSummaryService {
    private final TenantAccessService tenants;
    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final BillingService billing;
    private final MedicineRepository medicines;
    private final StockMovementRepository movements;
    private final AuditLogRepository auditLogs;

    public ReportSummaryService(TenantAccessService tenants, PatientRepository patients,
            DoctorRepository doctors, AppointmentRepository appointments, BillingService billing,
            MedicineRepository medicines, StockMovementRepository movements, AuditLogRepository auditLogs) {
        this.tenants = tenants;
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
        this.billing = billing;
        this.medicines = medicines;
        this.movements = movements;
        this.auditLogs = auditLogs;
    }

    public Map<String, Object> overview(LocalDate start, LocalDate end, String username) {
        validatePeriod(start, end);
        Long branchId = tenants.branchId(username);
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime to = end.plusDays(1).atStartOfDay();
        Map<String, Object> financial = billing.report(start, end, username);
        List<Medicine> inventory = branchId == null
                ? medicines.findAllByOrderByNameAsc()
                : medicines.findByBranchIdOrderByNameAsc(branchId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("periodStart", start);
        result.put("periodEnd", end);
        result.put("scope", branchId == null ? "PLATFORM" : "BRANCH");
        result.put("branchId", branchId);
        result.put("patients", branchId == null ? patients.count() : patients.countByBranchId(branchId));
        result.put("doctors", branchId == null ? doctors.count() : doctors.countByBranchId(branchId));
        result.put("appointments", branchId == null
                ? appointments.countByStartAtBetween(from, to)
                : appointments.countByPatient_BranchIdAndStartAtBetween(branchId, from, to));
        result.put("completedAppointments", countAppointments(branchId, from, to, AppointmentStatus.COMPLETED));
        result.put("cancelledAppointments", countAppointments(branchId, from, to, AppointmentStatus.CANCELLED));
        result.put("invoiceCount", financial.get("invoiceCount"));
        result.put("collected", financial.get("collected"));
        result.put("outstanding", financial.get("outstanding"));
        result.put("medicineCount", inventory.size());
        result.put("lowStockCount", inventory.stream().filter(m -> m.isActive() && m.getQuantity() <= m.getReorderLevel()).count());
        result.put("expiredMedicineCount", inventory.stream().filter(m -> m.isActive() && m.getExpiryDate() != null && m.getExpiryDate().isBefore(LocalDate.now())).count());
        result.put("stockMovementCount", branchId == null
                ? movements.count()
                : movements.countByMedicineBranchId(branchId));
        result.put("auditEvents", branchId == null
                ? auditLogs.countByOccurredAtBetween(start.atStartOfDay().toInstant(java.time.ZoneOffset.UTC), end.plusDays(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC))
                : auditLogs.countByBranchIdAndOccurredAtBetween(branchId, start.atStartOfDay().toInstant(java.time.ZoneOffset.UTC), end.plusDays(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC)));
        return result;
    }

    public List<Map<String, Object>> doctorPerformance(LocalDate start, LocalDate end, String username) {
        validatePeriod(start, end);
        Long branchId = tenants.branchId(username);
        LocalDateTime from = start.atStartOfDay();
        LocalDateTime to = end.plusDays(1).atStartOfDay();
        return (branchId == null ? doctors.findByActiveTrue() : doctors.findByBranchIdAndActiveTrue(branchId))
                .stream().map(doctor -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("doctorId", doctor.getId());
                    row.put("doctorName", doctor.getFullName());
                    row.put("specialty", doctor.getSpecialty());
                    row.put("branchId", doctor.getBranchId());
                    row.put("appointments", branchId == null
                            ? appointments.countByDoctor_IdAndStartAtBetween(doctor.getId(), from, to)
                            : appointments.countByDoctor_IdAndPatient_BranchIdAndStartAtBetween(doctor.getId(), branchId, from, to));
                    row.put("completedAppointments", branchId == null
                            ? appointments.countByDoctor_IdAndStartAtBetweenAndStatus(doctor.getId(), from, to, AppointmentStatus.COMPLETED)
                            : appointments.countByDoctor_IdAndPatient_BranchIdAndStartAtBetweenAndStatus(doctor.getId(), branchId, from, to, AppointmentStatus.COMPLETED));
                    return row;
                }).toList();
    }

    public List<Medicine> inventory(String username) {
        Long branchId = tenants.branchId(username);
        return branchId == null ? medicines.findAllByOrderByNameAsc() : medicines.findByBranchIdOrderByNameAsc(branchId);
    }

    public List<Invoice> invoices(LocalDate start, LocalDate end, String username) {
        validatePeriod(start, end);
        return billing.issuedBetween(start, end, username);
    }

    private long countAppointments(Long branchId, LocalDateTime from, LocalDateTime to, AppointmentStatus status) {
        return branchId == null
                ? appointments.countByStartAtBetweenAndStatus(from, to, status)
                : appointments.countByPatient_BranchIdAndStartAtBetweenAndStatus(branchId, from, to, status);
    }

    private void validatePeriod(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report period");
        }
        if (end.isAfter(start.plusYears(2))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Report period cannot exceed two years");
        }
    }
}
