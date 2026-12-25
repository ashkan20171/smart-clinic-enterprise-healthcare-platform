package com.ashkan.smartclinic.notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface MessageTemplateRepository extends JpaRepository<MessageTemplate,Long>{Optional<MessageTemplate> findByKeyAndChannel(String key,NotificationChannel channel);}
