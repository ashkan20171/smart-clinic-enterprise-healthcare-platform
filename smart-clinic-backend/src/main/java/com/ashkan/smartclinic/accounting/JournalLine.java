package com.ashkan.smartclinic.accounting;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

@Entity
@Table(name="journal_lines",indexes={@Index(name="idx_journal_line_account",columnList="account_code")})
public class JournalLine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="entry_id",nullable=false) private JournalEntry entry;
    @Column(name="account_code",nullable=false,length=12) private String accountCode;
    @Column(name="account_name",nullable=false,length=120) private String accountName;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal debit;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal credit;
    @Column(length=180) private String memo;
    protected JournalLine() { }
    public JournalLine(String accountCode,String accountName,BigDecimal debit,BigDecimal credit,String memo){this.accountCode=accountCode;this.accountName=accountName;this.debit=debit;this.credit=credit;this.memo=memo;}
    void setEntry(JournalEntry entry){this.entry=entry;}
    public Long getId(){return id;} public JournalEntry getEntry(){return entry;} public String getAccountCode(){return accountCode;}
    public String getAccountName(){return accountName;} public BigDecimal getDebit(){return debit;} public BigDecimal getCredit(){return credit;} public String getMemo(){return memo;}
}
