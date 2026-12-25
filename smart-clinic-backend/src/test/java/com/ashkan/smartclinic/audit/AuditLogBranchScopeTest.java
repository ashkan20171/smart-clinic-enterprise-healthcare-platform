package com.ashkan.smartclinic.audit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AuditLogBranchScopeTest {
 @Test void storesBranchScopeForAuditedMutation(){AuditLog log=new AuditLog("branch-admin","CREATE","Patient","/api/patients",true,17L);assertEquals(17L,log.getBranchId());assertTrue(log.isSuccessful());}
 @Test void platformEventsCanRemainUnscoped(){AuditLog log=new AuditLog("platform-admin","UPDATE","Branch","/api/branches",true,null);assertNull(log.getBranchId());}
}
