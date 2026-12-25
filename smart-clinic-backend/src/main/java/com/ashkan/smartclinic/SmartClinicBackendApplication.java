package com.ashkan.smartclinic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableScheduling
public class SmartClinicBackendApplication {
 public static void main(String[] args) { SpringApplication.run(SmartClinicBackendApplication.class, args); }
}
