package com.ashkan.smartclinic.reporting;

import com.ashkan.smartclinic.billing.Invoice;
import com.ashkan.smartclinic.pharmacy.Medicine;
import com.ashkan.smartclinic.finance.FinanceService;
import com.ashkan.smartclinic.accounting.LedgerService;
import com.ashkan.smartclinic.accounting.TreasuryService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {
    private final ReportSummaryService reports;
    private final StimulsoftReportService stimulsoft;
    private final FinanceService finance;
    private final LedgerService ledger;
    private final TreasuryService treasury;

    public ReportingController(ReportSummaryService reports, StimulsoftReportService stimulsoft, FinanceService finance, LedgerService ledger, TreasuryService treasury) {
        this.reports = reports;
        this.stimulsoft = stimulsoft;
        this.finance = finance;
        this.ledger = ledger;
        this.treasury = treasury;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview(@RequestParam LocalDate start, @RequestParam LocalDate end,
                                        java.security.Principal principal) {
        return reports.overview(start, end, principal.getName());
    }

    @GetMapping("/doctors")
    public List<Map<String, Object>> doctors(@RequestParam LocalDate start, @RequestParam LocalDate end,
                                             java.security.Principal principal) {
        return reports.doctorPerformance(start, end, principal.getName());
    }

    @GetMapping("/data/{reportKey}")
    public Map<String, Object> reportData(@PathVariable String reportKey,
            @RequestParam(required = false) LocalDate start, @RequestParam(required = false) LocalDate end,
            java.security.Principal principal) {
        LocalDate from = start == null ? LocalDate.now().withDayOfMonth(1) : start;
        LocalDate to = end == null ? LocalDate.now() : end;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("overview", reports.overview(from, to, principal.getName()));
        switch (reportKey) {
            case "overview" -> { }
            case "finance" -> data.put("invoices", reports.invoices(from, to, principal.getName()).stream().map(this::invoiceRow).toList());
            case "profit-loss" -> data.put("profitLoss", finance.overview(principal.getName(), from, to));
            case "trial-balance" -> data.put("trialBalance", ledger.trialBalance(principal.getName(), from, to));
            case "income-statement" -> data.put("incomeStatement", ledger.incomeStatement(principal.getName(), from, to));
            case "balance-sheet" -> data.put("balanceSheet", ledger.balanceSheet(principal.getName(), to));
            case "inventory" -> data.put("medicines", reports.inventory(principal.getName()).stream().map(this::medicineRow).toList());
            case "doctors" -> data.put("doctors", reports.doctorPerformance(from, to, principal.getName()));
            case "fixed-assets" -> data.put("fixedAssets", treasury.assets(principal.getName()));
            case "insurer-settlements" -> data.put("insurerSettlements", treasury.settlements(principal.getName()));
            case "treasury" -> { data.put("bankAccounts", treasury.bankAccounts(principal.getName())); data.put("bankTransactions", treasury.bankTransactions(principal.getName())); }
            case "tax-ledger" -> { ledger.chart(principal.getName()); data.put("taxLedger", ledger.accountLedger(principal.getName(), "2100", from, to)); }
            default -> throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Unknown report");
        }
        return data;
    }

    @GetMapping(value = "/export/{reportKey}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<ByteArrayResource> export(@PathVariable String reportKey,
            @RequestParam(defaultValue = "pdf") String format,
            @RequestParam(required = false) LocalDate start, @RequestParam(required = false) LocalDate end,
            java.security.Principal principal) {
        LocalDate from = start == null ? LocalDate.now().withDayOfMonth(1) : start;
        LocalDate to = end == null ? LocalDate.now() : end;
        Map<String, Object> payload = reportData(reportKey, from, to, principal);
        byte[] bytes = stimulsoft.export(reportKey, format, payload);
        String extension = format.equalsIgnoreCase("xlsx") ? "xlsx" : "pdf";
        MediaType type = extension.equals("pdf") ? MediaType.APPLICATION_PDF
                : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        return ResponseEntity.ok().contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=smart-clinic-" + reportKey + "." + extension)
                .body(new ByteArrayResource(bytes));
    }

    @GetMapping(value = "/finance.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> financeCsv(@RequestParam LocalDate start, @RequestParam LocalDate end,
                                             java.security.Principal principal) {
        StringBuilder csv = new StringBuilder("invoice_id,patient,doctor,gross,discount,insurance,patient_due,paid,balance,status,issued_at\n");
        for (Invoice invoice : reports.invoices(start, end, principal.getName())) {
            csv.append(invoice.getId()).append(',').append(cell(invoice.getAppointment().getPatient().getFullName())).append(',')
                    .append(cell(invoice.getAppointment().getDoctor().getFullName())).append(',')
                    .append(invoice.getGrossAmount()).append(',').append(invoice.getDiscountAmount()).append(',')
                    .append(invoice.getInsuranceCovered()).append(',').append(invoice.getPatientDue()).append(',')
                    .append(invoice.getPaidAmount()).append(',').append(invoice.getBalance()).append(',')
                    .append(invoice.getStatus()).append(',').append(invoice.getIssuedAt()).append('\n');
        }
        return csvDownload("smart-clinic-finance.csv", csv.toString());
    }

    @GetMapping(value = "/inventory.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> inventoryCsv(java.security.Principal principal) {
        StringBuilder csv = new StringBuilder("medicine_id,name,sku,category,unit,quantity,reorder_level,unit_price,expiry_date,active\n");
        for (Medicine medicine : reports.inventory(principal.getName())) {
            csv.append(medicine.getId()).append(',').append(cell(medicine.getName())).append(',')
                    .append(cell(medicine.getSku())).append(',').append(cell(medicine.getCategory())).append(',')
                    .append(cell(medicine.getUnit())).append(',').append(medicine.getQuantity()).append(',')
                    .append(medicine.getReorderLevel()).append(',').append(medicine.getUnitPrice()).append(',')
                    .append(medicine.getExpiryDate()).append(',').append(medicine.isActive()).append('\n');
        }
        return csvDownload("smart-clinic-inventory.csv", csv.toString());
    }

    private Map<String, Object> invoiceRow(Invoice i) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("invoiceId", i.getId()); row.put("patient", i.getAppointment().getPatient().getFullName());
        row.put("doctor", i.getAppointment().getDoctor().getFullName()); row.put("gross", i.getGrossAmount());
        row.put("discount", i.getDiscountAmount()); row.put("insurance", i.getInsuranceCovered());
        row.put("patientDue", i.getPatientDue()); row.put("paid", i.getPaidAmount());
        row.put("balance", i.getBalance()); row.put("status", i.getStatus()); row.put("issuedAt", i.getIssuedAt());
        return row;
    }

    private Map<String, Object> medicineRow(Medicine m) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("medicineId", m.getId()); row.put("name", m.getName()); row.put("sku", m.getSku());
        row.put("category", m.getCategory()); row.put("unit", m.getUnit()); row.put("quantity", m.getQuantity());
        row.put("reorderLevel", m.getReorderLevel()); row.put("unitPrice", m.getUnitPrice());
        row.put("expiryDate", m.getExpiryDate()); row.put("active", m.isActive());
        return row;
    }

    private String cell(String value) {
        String safe = value == null ? "" : value.replaceAll("^[=+@\\-]", "'$0");
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private ResponseEntity<byte[]> csvDownload(String filename, String csv) {
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] body = csv.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(body, 0, result, bom.length, body.length);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename).body(result);
    }
}
