package com.ashkan.smartclinic.pharmacy;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class MedicineTest {
 @Test void branchOwnershipIsRetained(){
  Medicine m=new Medicine("Paracetamol","MED-002","Analgesic","tablet",10,3,new BigDecimal("1.25"),null,42L);
  assertEquals(42L,m.getBranchId());
 }
 @Test void stockCanBeReceivedAndIssuedWithoutGoingNegative(){
  Medicine m=new Medicine("Paracetamol","MED-001","Analgesic","tablet",10,3,new BigDecimal("1.25"),null);
  m.changeStock(5); assertEquals(15,m.getQuantity());
  m.changeStock(-4); assertEquals(11,m.getQuantity());
  assertThrows(IllegalArgumentException.class,()->m.changeStock(-12));
  assertEquals(11,m.getQuantity());
 }
}
