package com.ashkan.smartclinic.accounting;

import jakarta.persistence.*;

@Entity
@Table(name = "ledger_accounts", uniqueConstraints = @UniqueConstraint(name = "uk_ledger_account_code", columnNames = "code"))
public class LedgerAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 12) private String code;
    @Column(nullable = false, length = 120) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private AccountType type;
    @Column(nullable = false) private boolean systemAccount = true;
    protected LedgerAccount() { }
    public LedgerAccount(String code, String name, AccountType type) { this.code=code; this.name=name; this.type=type; }
    public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;}
    public AccountType getType(){return type;} public boolean isSystemAccount(){return systemAccount;}
}
