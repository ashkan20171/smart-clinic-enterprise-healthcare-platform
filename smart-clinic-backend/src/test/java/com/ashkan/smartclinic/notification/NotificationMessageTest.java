package com.ashkan.smartclinic.notification;
import org.junit.jupiter.api.Test;import java.time.Instant;import static org.junit.jupiter.api.Assertions.*;
class NotificationMessageTest {
 @Test void failureRetriesAndEventuallyMovesToDeadLetter(){NotificationMessage m=new NotificationMessage(NotificationChannel.EMAIL,"a@example.com","subject","body",Instant.now());for(int i=0;i<4;i++){m.markFailure("temporary",5);assertEquals(NotificationStatus.PENDING,m.getStatus());}m.markFailure("permanent",5);assertEquals(NotificationStatus.DEAD,m.getStatus());assertEquals(5,m.getAttempts());}
 @Test void branchScopeIsRetained(){NotificationMessage m=new NotificationMessage(NotificationChannel.SMS,"+491234567","subject","body",Instant.now(),42L);assertEquals(42L,m.getBranchId());}
 @Test void successMarksMessageAsSent(){NotificationMessage m=new NotificationMessage(NotificationChannel.SMS,"+491234567","","body",Instant.now());m.markSent();assertEquals(NotificationStatus.SENT,m.getStatus());assertNotNull(m.getSentAt());}
}
