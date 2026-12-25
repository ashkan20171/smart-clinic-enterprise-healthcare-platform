package com.ashkan.smartclinic.billing;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
@Entity @Table(name="insurance_providers")
public class InsuranceProvider {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=140) private String name;
 @Column(nullable=false,precision=5,scale=2) private BigDecimal coveragePercent;
 @Column(nullable=false) private boolean active=true;
 protected InsuranceProvider(){}
 public InsuranceProvider(String name,BigDecimal coveragePercent){this.name=name;this.coveragePercent=coveragePercent;}
 public Long getId(){return id;} public String getName(){return name;} public BigDecimal getCoveragePercent(){return coveragePercent;} public boolean isActive(){return active;} public void update(String n,BigDecimal c,boolean a){name=n;coveragePercent=c;active=a;}
}