package com.ashkan.smartclinic.pharmacy;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "medicines", indexes = @Index(name = "idx_medicine_name", columnList = "name"))
public class Medicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 160) private String name;
    @Column(nullable = false, length = 64) private String sku;
    @Column(name = "branch_id") private Long branchId;
    @Column(length = 80) private String category;
    @Column(nullable = false, length = 32) private String unit;
    @Column(nullable = false) private int quantity;
    @Column(nullable = false) private int reorderLevel;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal unitPrice;
    private LocalDate expiryDate;
    @Column(nullable = false) private boolean active = true;

    protected Medicine() {}
    public Medicine(String name, String sku, String category, String unit, int quantity, int reorderLevel,
                    BigDecimal unitPrice, LocalDate expiryDate) {
        update(name, sku, category, unit, reorderLevel, unitPrice, expiryDate);
        this.quantity = quantity;
    }
    public Medicine(String name, String sku, String category, String unit, int quantity, int reorderLevel, BigDecimal unitPrice, LocalDate expiryDate, Long branchId) {
        this(name, sku, category, unit, quantity, reorderLevel, unitPrice, expiryDate); this.branchId = branchId;
    }
    @PrePersist void validateBranch() { if (branchId == null) throw new IllegalStateException("Medicine must belong to a clinic branch"); }
    public void update(String name, String sku, String category, String unit, int reorderLevel,
                       BigDecimal unitPrice, LocalDate expiryDate) {
        this.name=name; this.sku=sku; this.category=category; this.unit=unit;
        this.reorderLevel=reorderLevel; this.unitPrice=unitPrice; this.expiryDate=expiryDate;
    }
    public void changeStock(int delta) { if (quantity + delta < 0) throw new IllegalArgumentException("Insufficient stock"); quantity += delta; }
    public void setActive(boolean active) { this.active=active; }
    public Long getBranchId(){return branchId;} public void assignBranch(Long branchId){this.branchId=branchId;}
    public Long getId(){return id;} public String getName(){return name;} public String getSku(){return sku;}
    public String getCategory(){return category;} public String getUnit(){return unit;} public int getQuantity(){return quantity;}
    public int getReorderLevel(){return reorderLevel;} public BigDecimal getUnitPrice(){return unitPrice;}
    public LocalDate getExpiryDate(){return expiryDate;} public boolean isActive(){return active;}
}
