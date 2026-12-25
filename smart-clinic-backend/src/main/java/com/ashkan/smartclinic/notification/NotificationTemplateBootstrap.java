package com.ashkan.smartclinic.notification;
import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;
@Configuration public class NotificationTemplateBootstrap {
 @Bean CommandLineRunner seedNotificationTemplates(MessageTemplateRepository repo){return args->{
  seed(repo,"APPOINTMENT_CONFIRMED",NotificationChannel.SMS,null,"نوبت شما با پزشک {{doctorName}} در تاریخ {{appointmentDate}} ثبت شد. کد نوبت: {{appointmentId}}");
  seed(repo,"APPOINTMENT_CONFIRMED",NotificationChannel.EMAIL,"تأیید نوبت درمانگاه","سلام {{patientName}}، نوبت شما با پزشک {{doctorName}} در تاریخ {{appointmentDate}} ثبت شد. کد نوبت: {{appointmentId}}");
  seed(repo,"APPOINTMENT_REMINDER",NotificationChannel.SMS,null,"یادآوری: نوبت شما با پزشک {{doctorName}} در تاریخ {{appointmentDate}} است.");
  seed(repo,"APPOINTMENT_REMINDER",NotificationChannel.EMAIL,"یادآوری نوبت درمانگاه","سلام {{patientName}}، این پیام یادآوری نوبت شما با پزشک {{doctorName}} در تاریخ {{appointmentDate}} است.");
  seed(repo,"APPOINTMENT_CANCELLED",NotificationChannel.SMS,null,"نوبت شما با پزشک {{doctorName}} در تاریخ {{appointmentDate}} لغو شد.");
  seed(repo,"APPOINTMENT_CANCELLED",NotificationChannel.EMAIL,"لغو نوبت درمانگاه","سلام {{patientName}}، نوبت شما با پزشک {{doctorName}} در تاریخ {{appointmentDate}} لغو شد.");
 };}
 private void seed(MessageTemplateRepository r,String key,NotificationChannel c,String subject,String body){if(r.findByKeyAndChannel(key,c).isEmpty())r.save(new MessageTemplate(key,c,subject,body));}
}
