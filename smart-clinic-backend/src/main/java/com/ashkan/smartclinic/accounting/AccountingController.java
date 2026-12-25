package com.ashkan.smartclinic.accounting;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/accounting")
public class AccountingController {
    private final LedgerService service; private final SupplierBillRepository supplierBills; private final com.ashkan.smartclinic.auth.TenantAccessService tenants;
    public AccountingController(LedgerService service,SupplierBillRepository supplierBills,com.ashkan.smartclinic.auth.TenantAccessService tenants){this.service=service;this.supplierBills=supplierBills;this.tenants=tenants;}
    @GetMapping("/accounts") public List<Map<String,Object>> accounts(Principal p){return service.chart(p.getName());}
    @GetMapping("/journals") public List<Map<String,Object>> journals(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end,Principal p){return service.journals(p.getName(),start,end);}
    @PostMapping("/journals") @ResponseStatus(HttpStatus.CREATED) public JournalEntry create(@Valid @RequestBody AccountingRequests.JournalRequest r,Principal p){return service.createJournal(p.getName(),r);}
    @PostMapping("/journals/{id}/reverse") @ResponseStatus(HttpStatus.CREATED) public JournalEntry reverse(@PathVariable Long id,Principal p){return service.reverse(p.getName(),id);}
    @GetMapping("/reports/trial-balance") public List<Map<String,Object>> trial(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end,Principal p){return service.trialBalance(p.getName(),start,end);}
    @GetMapping("/reports/income-statement") public Map<String,Object> income(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end,Principal p){return service.incomeStatement(p.getName(),start,end);}
    @GetMapping("/reports/balance-sheet") public Map<String,Object> balance(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate asOf,Principal p){return service.balanceSheet(p.getName(),asOf);}

    @GetMapping("/supplier-bills") public List<SupplierBill> supplierBills(Principal p){Long branch=tenants.branchId(p.getName());return branch==null?supplierBills.findAllByOrderByDueDateAsc():supplierBills.findByBranchIdOrderByDueDateAsc(branch);}
    @PostMapping("/supplier-bills") @ResponseStatus(HttpStatus.CREATED) public SupplierBill createSupplierBill(@Valid @RequestBody SupplierBillRequests.Create r,Principal p){return service.createSupplierBill(p.getName(),supplierBills,r);}
    @PostMapping("/supplier-bills/{id}/payments") public SupplierBill paySupplierBill(@PathVariable Long id,@Valid @RequestBody SupplierBillRequests.Pay r,Principal p){return service.paySupplierBill(p.getName(),supplierBills,id,r);}
    @GetMapping("/ledger/{code}") public Map<String,Object> ledger(@PathVariable String code,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate start,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate end,Principal p){return service.accountLedger(p.getName(),code,start,end);}
}
