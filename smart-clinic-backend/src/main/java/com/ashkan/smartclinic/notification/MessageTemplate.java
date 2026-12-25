package com.ashkan.smartclinic.notification;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="message_templates", uniqueConstraints=@UniqueConstraint(name="uk_template_key_channel", columnNames={"template_key","channel"}))
public class MessageTemplate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="template_key",nullable=false,length=80) private String key;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private NotificationChannel channel;
 @Column(length=160) private String subject;
 @Column(nullable=false,length=3000) private String body;
 @Column(nullable=false) private boolean enabled=true;
 @Column(nullable=false) private Instant updatedAt=Instant.now();
 protected MessageTemplate(){}
 public MessageTemplate(String key,NotificationChannel channel,String subject,String body){this.key=key;this.channel=channel;this.subject=subject;this.body=body;}
 @PreUpdate void touch(){updatedAt=Instant.now();}
 public Long getId(){return id;} public String getKey(){return key;} public NotificationChannel getChannel(){return channel;} public String getSubject(){return subject;} public String getBody(){return body;} public boolean isEnabled(){return enabled;} public Instant getUpdatedAt(){return updatedAt;}
 public void update(String subject,String body,boolean enabled){this.subject=subject;this.body=body;this.enabled=enabled;}
}
