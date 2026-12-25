package com.ashkan.smartclinic.notification;
import org.slf4j.*;import org.springframework.context.annotation.Profile;import org.springframework.stereotype.Component;
/** Development adapter: logs delivery requests; it does not contact real recipients. */
@Component @Profile("!production")
public class LoggingNotificationProvider implements NotificationProvider {
 private static final Logger log=LoggerFactory.getLogger(LoggingNotificationProvider.class);
 public void send(NotificationChannel channel,String recipient,String subject,String body){log.info("[DEMO NOTIFICATION] channel={}, recipient={}, subject={}, bodyLength={}",channel,recipient,subject,body==null?0:body.length());}
}
