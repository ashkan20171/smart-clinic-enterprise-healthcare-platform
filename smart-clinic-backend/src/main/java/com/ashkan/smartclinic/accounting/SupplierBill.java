package com.ashkan.smartclinic.accounting;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name="supplier_bills", indexes={@Index(name="idx_supplier_bill_branch_due",columnList="branch_id,due_date")}, uniqueConstraints=@UniqueConstraint(name="uk_supplier_bill_ref",columnNames={"branch_id","invoice_number"}))
public class SupplierBill {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Version private Long version;
 @Column(name="branch_id") private Long branchId;
 @Column(name="supplier_name",nullable=false,length=160) private String supplierName;
 @Column(name="invoice_number",nullable=false,length=80) private String invoiceNumber;
 @Column(name="expense_account_code",nullable=false,length=12) private String expenseAccountCode;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
 @Column(name="paid_amount",nullable=false,precision=19,scale=2) private BigDecimal paidAmount=BigDecimal.ZERO;
 @Column(name="issue_date",nullable=false) private LocalDate issueDate;
 @Column(name="due_date",nullable=false) private LocalDate dueDate;
 @Column(nullable=false,length=20) private String status="OPEN";
 @Column(name="created_by",nullable=false,length=120) private String createdBy;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected SupplierBill(){}
 public SupplierBill(Long branchId,String supplierName,String invoiceNumber,String expenseAccountCode,BigDecimal amount,LocalDate issueDate,LocalDate dueDate,String createdBy){this.branchId=branchId;this.supplierName=supplierName;this.invoiceNumber=invoiceNumber;this.expenseAccountCode=expenseAccountCode;this.amount=amount;this.issueDate=issueDate;this.dueDate=dueDate;this.createdBy=createdBy;}
 public void applyPayment(BigDecimal value){paidAmount=paidAmount.add(value);status=paidAmount.compareTo(amount)>=0?"PAID":"PARTIALLY_PAID";}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public String getSupplierName(){return supplierName;} public String getInvoiceNumber(){return invoiceNumber;} public String getExpenseAccountCode(){return expenseAccountCode;} public BigDecimal getAmount(){return amount;} public BigDecimal getPaidAmount(){return paidAmount;} public BigDecimal getBalance(){return amount.subtract(paidAmount);} public LocalDate getIssueDate(){return issueDate;} public LocalDate getDueDate(){return dueDate;} public String getStatus(){return status;}
}
