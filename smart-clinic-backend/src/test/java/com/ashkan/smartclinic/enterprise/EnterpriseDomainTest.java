package com.ashkan.smartclinic.enterprise;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EnterpriseDomainTest {
 @Test void branchStoresIdentityAndContactDetails(){Branch b=new Branch("Central","CENTRAL","Main Street","+49000");assertEquals("Central",b.getName());assertEquals("CENTRAL",b.getCode());assertTrue(b.isActive());}
 @Test void staffIsAssignedToABranch(){StaffMember s=new StaffMember(7L,"Alex Smith","Nurse","alex@example.org","+49000");assertEquals(7L,s.getBranchId());assertEquals("Nurse",s.getPosition());assertTrue(s.isActive());}
 @Test void roomRetainsCapacityAndBranch(){ClinicRoom r=new ClinicRoom(3L,"Consultation 1","C-01","CONSULTATION",2);assertEquals(3L,r.getBranchId());assertEquals(2,r.getCapacity());}
}
