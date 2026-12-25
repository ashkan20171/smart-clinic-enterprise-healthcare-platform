package com.ashkan.smartclinic.accounting;

import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.audit.AuditLogService;
import com.ashkan.smartclinic.billing.Payment;
import com.ashkan.smartclinic.billing.PaymentMethod;
import com.ashkan.smartclinic.common.ApiException;
import com.ashkan.smartclinic.finance.Expense;
import com.ashkan.smartclinic.finance.ExpenseCategory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class LedgerService {
    private final LedgerAccountRepository accounts;
    private final JournalEntryRepository entries;
    private final TenantAccessService tenants;
    private final AuditLogService audit;
    private final FiscalPeriodRepository fiscalPeriods;
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    public LedgerService(LedgerAccountRepository accounts, JournalEntryRepository entries, TenantAccessService tenants, AuditLogService audit, FiscalPeriodRepository fiscalPeriods) {
        this.accounts=accounts; this.entries=entries; this.tenants=tenants; this.audit=audit; this.fiscalPeriods=fiscalPeriods;
    }

    void ensureChart() {
        Object[][] chart={
            {"1000","صندوق نقدی",AccountType.ASSET},{"1010","حساب بانکی",AccountType.ASSET},{"1020","وجوه در راه کارت و آنلاین",AccountType.ASSET},
            {"1100","مطالبات از بیماران",AccountType.ASSET},{"1110","مطالبات از شرکت‌های بیمه",AccountType.ASSET},{"1500","دارایی ثابت",AccountType.ASSET},{"1590","استهلاک انباشته",AccountType.CONTRA_ASSET},
            {"2000","حساب‌های پرداختنی تأمین‌کنندگان",AccountType.LIABILITY},{"2010","بدهی‌های تجاری متفرقه",AccountType.LIABILITY},{"2100","مالیات و عوارض پرداختنی",AccountType.LIABILITY},
            {"3000","سرمایه و حقوق مالکانه",AccountType.EQUITY},{"3100","سود انباشته",AccountType.EQUITY},
            {"4000","درآمد خدمات درمانی",AccountType.REVENUE},{"4010","سایر درآمدها",AccountType.REVENUE},
            {"5000","هزینه حقوق و دستمزد",AccountType.EXPENSE},{"5010","هزینه اجاره",AccountType.EXPENSE},{"5020","هزینه آب و برق و گاز",AccountType.EXPENSE},
            {"5030","هزینه ملزومات پزشکی",AccountType.EXPENSE},{"5040","هزینه دارو",AccountType.EXPENSE},{"5050","هزینه تجهیزات",AccountType.EXPENSE},
            {"5060","هزینه نگهداری و تعمیرات",AccountType.EXPENSE},{"5070","هزینه بازاریابی",AccountType.EXPENSE},{"5080","هزینه بیمه",AccountType.EXPENSE},
            {"5090","هزینه اداری",AccountType.EXPENSE},{"5099","سایر هزینه‌ها",AccountType.EXPENSE},{"5100","هزینه استهلاک",AccountType.EXPENSE},{"5120","هزینه مالیات و عوارض",AccountType.EXPENSE}
        };
        for(Object[] row:chart){String code=(String)row[0];if(accounts.findByCode(code).isEmpty())accounts.save(new LedgerAccount(code,(String)row[1],(AccountType)row[2]));}
    }

    public List<Map<String,Object>> chart(String username) {
        ensureChart();
        return accounts.findAllByOrderByCodeAsc().stream().map(a->{Map<String,Object> m=new LinkedHashMap<>();m.put("code",a.getCode());m.put("name",a.getName());m.put("type",a.getType());return m;}).toList();
    }

    public JournalEntry createJournal(String username, AccountingRequests.JournalRequest request) {
        ensureChart();
        if(request.entryDate().isAfter(LocalDate.now()))throw new ApiException(HttpStatus.BAD_REQUEST,"Journal date cannot be in the future");
        assertFiscalPeriodOpen(tenants.branchId(username),request.entryDate());
        BigDecimal debit=ZERO,credit=ZERO;
        JournalEntry entry=new JournalEntry(tenants.branchId(username),request.entryDate(),request.description().trim(),clean(request.reference()),"MANUAL",null,username);
        for(AccountingRequests.LineRequest line:request.lines()){
            BigDecimal d=money(line.debit()),c=money(line.credit());
            if(d.signum()<0||c.signum()<0||(d.signum()>0&&c.signum()>0)||(d.signum()==0&&c.signum()==0))throw new ApiException(HttpStatus.BAD_REQUEST,"Each journal line must contain either debit or credit");
            LedgerAccount account=accounts.findByCode(line.accountCode().trim()).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"Unknown account code: "+line.accountCode()));
            debit=debit.add(d);credit=credit.add(c);entry.addLine(new JournalLine(account.getCode(),account.getName(),d,c,clean(line.memo())));
        }
        if(debit.signum()<=0||debit.compareTo(credit)!=0)throw new ApiException(HttpStatus.BAD_REQUEST,"Journal entry is not balanced");
        JournalEntry saved=entries.save(entry);audit.record(username,"ACCOUNTING_JOURNAL_POSTED","JOURNAL_ENTRY","/api/accounting/journals/"+saved.getId(),true);return saved;
    }

    public JournalEntry reverse(String username,Long id){
        Long branch=tenants.branchId(username);
        JournalEntry original=(branch==null?entries.findById(id):entries.findByIdAndBranchId(id,branch)).orElseThrow(()->ApiException.notFound("Journal entry"));
        return reverseEntry(username, original);
    }

    public void reverseSource(String username,String sourceType,Long sourceId){
        entries.findFirstBySourceTypeAndSourceId(sourceType,sourceId).ifPresent(original -> {
            Long branch=tenants.branchId(username);
            if(branch!=null&&!branch.equals(original.getBranchId()))throw ApiException.notFound("Journal entry");
            reverseEntry(username,original);
        });
    }

    private JournalEntry reverseEntry(String username,JournalEntry original){
        Long id=original.getId();
        assertFiscalPeriodOpen(original.getBranchId(),LocalDate.now());
        if("REVERSAL".equals(original.getSourceType()))throw ApiException.conflict("A reversal entry cannot be reversed");
        if(entries.existsBySourceTypeAndSourceId("REVERSAL",id))throw ApiException.conflict("Journal entry has already been reversed");
        JournalEntry reversal=new JournalEntry(original.getBranchId(),LocalDate.now(),"برگشت سند شماره "+id,"REV-"+id,"REVERSAL",id,username);
        for(JournalLine line:original.getLines())reversal.addLine(new JournalLine(line.getAccountCode(),line.getAccountName(),line.getCredit(),line.getDebit(),"برگشت: "+Optional.ofNullable(line.getMemo()).orElse("")));
        JournalEntry saved=entries.save(reversal);audit.record(username,"ACCOUNTING_JOURNAL_REVERSED","JOURNAL_ENTRY","/api/accounting/journals/"+id,true);return saved;
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> journals(String username,LocalDate start,LocalDate end){validate(start,end);return scoped(username,start,end).stream().map(this::entryView).toList();}

    @Transactional(readOnly=true)
    public List<Map<String,Object>> trialBalance(String username,LocalDate start,LocalDate end){
        validate(start,end);List<JournalEntry> rows=scoped(username,LocalDate.of(1900,1,1),end);Map<String,Totals> totals=aggregate(rows);
        return accounts.findAllByOrderByCodeAsc().stream().map(a->{Totals t=totals.getOrDefault(a.getCode(),new Totals());BigDecimal balance=t.debit.subtract(t.credit);Map<String,Object> m=new LinkedHashMap<>();m.put("accountCode",a.getCode());m.put("accountName",a.getName());m.put("type",a.getType());m.put("debit",money(balance.signum()>0?balance:ZERO));m.put("credit",money(balance.signum()<0?balance.negate():ZERO));return m;}).filter(m->((BigDecimal)m.get("debit")).signum()!=0||((BigDecimal)m.get("credit")).signum()!=0).toList();
    }

    @Transactional(readOnly=true)
    public Map<String,Object> incomeStatement(String username,LocalDate start,LocalDate end){validate(start,end);Map<String,Totals> totals=aggregate(scoped(username,start,end).stream().filter(e->!"YEAR_CLOSE".equals(e.getSourceType())).toList());List<Map<String,Object>> revenue=new ArrayList<>(),expense=new ArrayList<>();BigDecimal rev=ZERO,cost=ZERO;
        for(LedgerAccount a:accounts.findAllByOrderByCodeAsc()){Totals t=totals.getOrDefault(a.getCode(),new Totals());if(a.getType()==AccountType.REVENUE){BigDecimal v=t.credit.subtract(t.debit);if(v.signum()!=0){revenue.add(accountAmount(a,v));rev=rev.add(v);}}if(a.getType()==AccountType.EXPENSE){BigDecimal v=t.debit.subtract(t.credit);if(v.signum()!=0){expense.add(accountAmount(a,v));cost=cost.add(v);}}}
        Map<String,Object> out=new LinkedHashMap<>();out.put("periodStart",start);out.put("periodEnd",end);out.put("revenue",revenue);out.put("expenses",expense);out.put("totalRevenue",money(rev));out.put("totalExpenses",money(cost));out.put("netResult",money(rev.subtract(cost)));return out;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> balanceSheet(String username,LocalDate asOf){if(asOf==null)throw new ApiException(HttpStatus.BAD_REQUEST,"asOf is required");Map<String,Totals> totals=aggregate(scoped(username,LocalDate.of(1900,1,1),asOf));List<Map<String,Object>> assets=new ArrayList<>(),liabilities=new ArrayList<>(),equity=new ArrayList<>();BigDecimal aTotal=ZERO,lTotal=ZERO,eTotal=ZERO,revenue=ZERO,expense=ZERO;
        for(LedgerAccount a:accounts.findAllByOrderByCodeAsc()){Totals t=totals.getOrDefault(a.getCode(),new Totals());if(a.getType()==AccountType.ASSET){BigDecimal v=t.debit.subtract(t.credit);if(v.signum()!=0){assets.add(accountAmount(a,v));aTotal=aTotal.add(v);}}else if(a.getType()==AccountType.CONTRA_ASSET){BigDecimal v=t.credit.subtract(t.debit);if(v.signum()!=0){assets.add(accountAmount(a,v.negate()));aTotal=aTotal.subtract(v);}}else if(a.getType()==AccountType.LIABILITY){BigDecimal v=t.credit.subtract(t.debit);if(v.signum()!=0){liabilities.add(accountAmount(a,v));lTotal=lTotal.add(v);}}else if(a.getType()==AccountType.EQUITY){BigDecimal v=t.credit.subtract(t.debit);if(v.signum()!=0){equity.add(accountAmount(a,v));eTotal=eTotal.add(v);}}else if(a.getType()==AccountType.REVENUE)revenue=revenue.add(t.credit.subtract(t.debit));else if(a.getType()==AccountType.EXPENSE)expense=expense.add(t.debit.subtract(t.credit));}
        BigDecimal currentResult=revenue.subtract(expense);Map<String,Object> out=new LinkedHashMap<>();out.put("asOf",asOf);out.put("assets",assets);out.put("liabilities",liabilities);out.put("equity",equity);out.put("accumulatedEarnings",money(currentResult));out.put("totalAssets",money(aTotal));out.put("totalLiabilities",money(lTotal));out.put("totalEquityAndEarnings",money(lTotal.add(eTotal).add(currentResult)));out.put("balanceDifference",money(aTotal.subtract(lTotal.add(eTotal).add(currentResult))));return out;
    }

    @Transactional(readOnly=true)
    public Map<String,Object> accountLedger(String username,String code,LocalDate start,LocalDate end){validate(start,end);LedgerAccount account=accounts.findByCode(code).orElseThrow(()->ApiException.notFound("Account"));List<Map<String,Object>> rows=new ArrayList<>();BigDecimal debit=ZERO,credit=ZERO,running=ZERO;
        List<JournalEntry> ordered=scoped(username,start,end).stream().sorted(Comparator.comparing(JournalEntry::getEntryDate).thenComparing(JournalEntry::getId)).toList();
        for(JournalEntry e:ordered)for(JournalLine l:e.getLines())if(l.getAccountCode().equals(code)){debit=debit.add(l.getDebit());credit=credit.add(l.getCredit());running=running.add(l.getDebit()).subtract(l.getCredit());Map<String,Object> m=new LinkedHashMap<>();m.put("entryId",e.getId());m.put("date",e.getEntryDate());m.put("description",e.getDescription());m.put("reference",e.getReference());m.put("debit",l.getDebit());m.put("credit",l.getCredit());m.put("runningBalance",money(running));rows.add(m);}
        Map<String,Object> out=new LinkedHashMap<>();out.put("accountCode",account.getCode());out.put("accountName",account.getName());out.put("lines",rows);out.put("totalDebit",money(debit));out.put("totalCredit",money(credit));out.put("netDebitBalance",money(running));return out;
    }

    public void postExpense(String username,Expense expense){ensureChart();assertFiscalPeriodOpen(expense.getBranchId(),expense.getExpenseDate());if(entries.existsBySourceTypeAndSourceId("EXPENSE",expense.getId()))return;String expenseCode=switch(expense.getCategory()){case SALARIES->"5000";case RENT->"5010";case UTILITIES->"5020";case MEDICAL_SUPPLIES->"5030";case MEDICINES->"5040";case EQUIPMENT->"5050";case MAINTENANCE->"5060";case MARKETING->"5070";case INSURANCE->"5080";case ADMINISTRATION->"5090";case OTHER->"5099";};String cashCode=cashCode(expense.getMethod());LedgerAccount d=accounts.findByCode(expenseCode).orElseThrow();LedgerAccount c=accounts.findByCode(cashCode).orElseThrow();JournalEntry e=new JournalEntry(expense.getBranchId(),expense.getExpenseDate(),"ثبت خودکار هزینه: "+expense.getCategory(),expense.getReference(),"EXPENSE",expense.getId(),username);e.addLine(new JournalLine(d.getCode(),d.getName(),money(expense.getAmount()),ZERO,expense.getDescription()));e.addLine(new JournalLine(c.getCode(),c.getName(),ZERO,money(expense.getAmount()),"پرداخت هزینه"));entries.save(e);}
    public void postInvoice(String username,com.ashkan.smartclinic.billing.Invoice invoice){
        ensureChart(); if(entries.existsBySourceTypeAndSourceId("INVOICE",invoice.getId()))return;
        Long branch=invoice.getAppointment().getPatient().getBranchId();
        assertFiscalPeriodOpen(branch,invoice.getIssuedAt().atZone(java.time.ZoneOffset.UTC).toLocalDate());
        BigDecimal patient=money(invoice.getPatientDue()), insurer=money(invoice.getInsuranceCovered()), revenue=money(invoice.getGrossAmount().subtract(invoice.getDiscountAmount()));
        if(revenue.signum()==0)return;
        JournalEntry e=new JournalEntry(branch,invoice.getIssuedAt().atZone(java.time.ZoneOffset.UTC).toLocalDate(),"صدور فاکتور شماره "+invoice.getId(),"INV-"+invoice.getId(),"INVOICE",invoice.getId(),username);
        if(patient.signum()>0){LedgerAccount a=accounts.findByCode("1100").orElseThrow();e.addLine(new JournalLine(a.getCode(),a.getName(),patient,ZERO,"مطالبات از بیمار"));}
        if(insurer.signum()>0){LedgerAccount a=accounts.findByCode("1110").orElseThrow();e.addLine(new JournalLine(a.getCode(),a.getName(),insurer,ZERO,"مطالبات از بیمه"));}
        LedgerAccount rev=accounts.findByCode("4000").orElseThrow();e.addLine(new JournalLine(rev.getCode(),rev.getName(),ZERO,revenue,"درآمد تعهدی خدمات درمانی"));entries.save(e);
    }
    public void postPayment(String username,Payment payment){ensureChart();if(entries.existsBySourceTypeAndSourceId("PAYMENT",payment.getId()))return;Long paymentBranch=payment.getInvoice().getAppointment().getPatient().getBranchId();assertFiscalPeriodOpen(paymentBranch,payment.getPaidAt().atZone(java.time.ZoneOffset.UTC).toLocalDate());Long branch=payment.getInvoice().getAppointment().getPatient().getBranchId();String cashCode=cashCode(payment.getMethod());LedgerAccount d=accounts.findByCode(cashCode).orElseThrow(),c=accounts.findByCode("1100").orElseThrow();JournalEntry e=new JournalEntry(branch,payment.getPaidAt().atZone(java.time.ZoneOffset.UTC).toLocalDate(),"دریافت وجه فاکتور شماره "+payment.getInvoice().getId(),payment.getReference(),"PAYMENT",payment.getId(),username);e.addLine(new JournalLine(d.getCode(),d.getName(),money(payment.getAmount()),ZERO,"دریافت وجه از بیمار"));e.addLine(new JournalLine(c.getCode(),c.getName(),ZERO,money(payment.getAmount()),"تسویه مطالبات بیمار"));entries.save(e);}

    public SupplierBill createSupplierBill(String username,SupplierBillRepository repo,SupplierBillRequests.Create r){
        ensureChart(); assertFiscalPeriodOpen(tenants.branchId(username),r.issueDate()); if(r.dueDate().isBefore(r.issueDate())||r.issueDate().isAfter(LocalDate.now()))throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid supplier bill dates");
        LedgerAccount expense=accounts.findByCode(r.expenseAccountCode()).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"Unknown expense account"));
        if(expense.getType()!=AccountType.EXPENSE)throw new ApiException(HttpStatus.BAD_REQUEST,"Supplier bill must map to an expense account");
        Long branch=tenants.branchId(username);String number=r.invoiceNumber().trim();if(repo.existsByBranchIdAndInvoiceNumber(branch,number))throw ApiException.conflict("Supplier invoice number already exists");
        SupplierBill bill=repo.save(new SupplierBill(branch,r.supplierName().trim(),number,expense.getCode(),money(r.amount()),r.issueDate(),r.dueDate(),username));
        LedgerAccount payable=accounts.findByCode("2000").orElseThrow();JournalEntry e=new JournalEntry(branch,r.issueDate(),"ثبت فاکتور تأمین‌کننده: "+r.supplierName(),number,"SUPPLIER_BILL",bill.getId(),username);e.addLine(new JournalLine(expense.getCode(),expense.getName(),money(r.amount()),ZERO,"هزینه تحقق‌یافته"));e.addLine(new JournalLine(payable.getCode(),payable.getName(),ZERO,money(r.amount()),"بدهی به تأمین‌کننده"));entries.save(e);audit.record(username,"SUPPLIER_BILL_CREATED","SUPPLIER_BILL","/api/accounting/supplier-bills/"+bill.getId(),true);return bill;
    }
    public SupplierBill paySupplierBill(String username,SupplierBillRepository repo,Long id,SupplierBillRequests.Pay r){
        Long branch=tenants.branchId(username);assertFiscalPeriodOpen(branch,LocalDate.now());SupplierBill bill=(branch==null?repo.findById(id):repo.findByIdAndBranchId(id,branch)).orElseThrow(()->ApiException.notFound("Supplier bill"));BigDecimal amount=money(r.amount());if(amount.signum()<=0||amount.compareTo(bill.getBalance())>0)throw new ApiException(HttpStatus.BAD_REQUEST,"Payment exceeds supplier bill balance");String cash=switch(r.paymentMethod().toUpperCase(Locale.ROOT)){case "CASH"->"1000";case "BANK_TRANSFER"->"1010";case "CARD","ONLINE"->"1020";default->throw new ApiException(HttpStatus.BAD_REQUEST,"Unsupported payment method");};bill.applyPayment(amount);LedgerAccount payable=accounts.findByCode("2000").orElseThrow(),cashAccount=accounts.findByCode(cash).orElseThrow();JournalEntry e=new JournalEntry(bill.getBranchId(),LocalDate.now(),"پرداخت بدهی تأمین‌کننده "+bill.getSupplierName(),clean(r.reference()),"SUPPLIER_PAYMENT",bill.getId(),username);e.addLine(new JournalLine(payable.getCode(),payable.getName(),amount,ZERO,"کاهش بدهی تأمین‌کننده"));e.addLine(new JournalLine(cashAccount.getCode(),cashAccount.getName(),ZERO,amount,"پرداخت به تأمین‌کننده"));entries.save(e);audit.record(username,"SUPPLIER_BILL_PAID","SUPPLIER_BILL","/api/accounting/supplier-bills/"+id,true);return bill;
    }


    private void assertFiscalPeriodOpen(Long branchId,LocalDate date){fiscalPeriods.findFirstByBranchIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(branchId,"CLOSED",date,date).ifPresent(p->{throw ApiException.conflict("Fiscal period is closed for posting date "+date);});}
    private String cashCode(PaymentMethod method){if(method==null)return "1000";return switch(method){case CASH->"1000";case BANK_TRANSFER->"1010";case CARD,ONLINE->"1020";};}
    private List<JournalEntry> scoped(String username,LocalDate start,LocalDate end){Long branch=tenants.branchId(username);return branch==null?entries.findByEntryDateBetweenOrderByEntryDateDescPostedAtDesc(start,end):entries.findByBranchIdAndEntryDateBetweenOrderByEntryDateDescPostedAtDesc(branch,start,end);}
    private Map<String,Totals> aggregate(List<JournalEntry> rows){Map<String,Totals> map=new HashMap<>();for(JournalEntry e:rows)for(JournalLine l:e.getLines()){Totals t=map.computeIfAbsent(l.getAccountCode(),k->new Totals());t.debit=t.debit.add(l.getDebit());t.credit=t.credit.add(l.getCredit());}return map;}
    private Map<String,Object> entryView(JournalEntry e){Map<String,Object> m=new LinkedHashMap<>();m.put("id",e.getId());m.put("branchId",e.getBranchId());m.put("entryDate",e.getEntryDate());m.put("description",e.getDescription());m.put("reference",e.getReference());m.put("sourceType",e.getSourceType());m.put("sourceId",e.getSourceId());m.put("createdBy",e.getCreatedBy());m.put("postedAt",e.getPostedAt());m.put("lines",e.getLines().stream().map(l->{Map<String,Object>x=new LinkedHashMap<>();x.put("accountCode",l.getAccountCode());x.put("accountName",l.getAccountName());x.put("debit",l.getDebit());x.put("credit",l.getCredit());x.put("memo",l.getMemo());return x;}).toList());return m;}
    private Map<String,Object> accountAmount(LedgerAccount a,BigDecimal value){Map<String,Object>m=new LinkedHashMap<>();m.put("accountCode",a.getCode());m.put("accountName",a.getName());m.put("amount",money(value));return m;}
    private void validate(LocalDate start,LocalDate end){if(start==null||end==null||end.isBefore(start)||end.isAfter(start.plusYears(5)))throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid accounting date range (maximum 5 years)");}
    private BigDecimal money(BigDecimal v){return v==null?ZERO:v.setScale(2,RoundingMode.HALF_UP);}private String clean(String v){return v==null||v.isBlank()?null:v.trim();}
    private static class Totals{BigDecimal debit=ZERO,credit=ZERO;}
}
