package com.ashkan.smartclinic.notification;
/** Adapter boundary. Production SMS/email providers can implement this interface. */
public interface NotificationProvider { void send(NotificationChannel channel,String recipient,String subject,String body); }
