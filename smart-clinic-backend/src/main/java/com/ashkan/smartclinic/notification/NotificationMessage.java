package com.ashkan.smartclinic.notification;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="notification_messages", indexes={@Index(name="idx_notification_due",columnList="status,next_attempt_at"),@Index(name="idx_notification_recipient",columnList="recipient"),@Index(name="idx_notification_branch_created",columnList="branch_id,created_at")})
public class NotificationMessage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private NotificationChannel channel;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private NotificationStatus status=NotificationStatus.PENDING;
 @Column(nullable=false,length=254) private String recipient;
 @Column(name="branch_id") private Long branchId;
 @Column(length=160) private String subject;
 @Column(nullable=false,length=4000) private String body;
 @Column(nullable=false) private Instant scheduledAt;
 @Column(name="next_attempt_at",nullable=false) private Instant nextAttemptAt;
 @Column(nullable=false) private int attempts=0;
 @Column(length=1000) private String lastError;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 @Column private Instant sentAt;
 protected NotificationMessage(){}
 public NotificationMessage(NotificationChannel c,String recipient,String subject,String body,Instant scheduledAt){this(c,recipient,subject,body,scheduledAt,null);}
 public NotificationMessage(NotificationChannel c,String recipient,String subject,String body,Instant scheduledAt,Long branchId){this.branchId=branchId;this.channel=c;this.recipient=recipient;this.subject=subject;this.body=body;this.scheduledAt=scheduledAt;this.nextAttemptAt=scheduledAt;}
 public Long getId(){return id;} public Long getBranchId(){return branchId;} public NotificationChannel getChannel(){return channel;} public NotificationStatus getStatus(){return status;} public String getRecipient(){return recipient;} public String getSubject(){return subject;} public String getBody(){return body;} public Instant getScheduledAt(){return scheduledAt;} public Instant getNextAttemptAt(){return nextAttemptAt;} public int getAttempts(){return attempts;} public String getLastError(){return lastError;} public Instant getCreatedAt(){return createdAt;} public Instant getSentAt(){return sentAt;}
 public void markSent(){status=NotificationStatus.SENT;sentAt=Instant.now();lastError=null;}
 public void markFailure(String error,int maxAttempts){attempts++;lastError=error==null?"Delivery failed":error; if(attempts>=maxAttempts){status=NotificationStatus.DEAD;}else{status=NotificationStatus.PENDING;nextAttemptAt=Instant.now().plusSeconds(Math.min(3600L,30L*(1L<<Math.min(attempts,6))));}}
}
