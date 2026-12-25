package com.ashkan.smartclinic.appointment;
import com.ashkan.smartclinic.patient.Patient;
import com.ashkan.smartclinic.doctor.Doctor;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="appointments",indexes=@Index(name="idx_appointment_start",columnList="start_at"))
public class Appointment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="patient_id",nullable=false) private Patient patient;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="doctor_id",nullable=false) private Doctor doctor;
 @Column(name="start_at",nullable=false) private LocalDateTime startAt;
 @Column(name="end_at",nullable=false) private LocalDateTime endAt;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private AppointmentStatus status=AppointmentStatus.SCHEDULED;
 @Column(length=1000) private String notes;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected Appointment(){}
 public Appointment(Patient p,Doctor d,LocalDateTime s,LocalDateTime e,String n){patient=p;doctor=d;startAt=s;endAt=e;notes=n;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public Doctor getDoctor(){return doctor;} public LocalDateTime getStartAt(){return startAt;} public LocalDateTime getEndAt(){return endAt;} public AppointmentStatus getStatus(){return status;} public String getNotes(){return notes;} public Instant getCreatedAt(){return createdAt;}
 public void update(LocalDateTime s,LocalDateTime e,String n){startAt=s;endAt=e;notes=n;}
 public void setStatus(AppointmentStatus s){status=s;}
}
