package com.ashkan.smartclinic.medicalrecord;
import com.ashkan.smartclinic.patient.Patient;
import com.ashkan.smartclinic.doctor.Doctor;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="medical_records")
public class MedicalRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="patient_id",nullable=false) private Patient patient;
 @ManyToOne(optional=false) @JoinColumn(name="doctor_id",nullable=false) private Doctor doctor;
 @Column(nullable=false,length=2000) private String diagnosis;
 @Column(length=4000) private String treatment;
 @Column(length=4000) private String prescription;
 @Column(length=4000) private String notes;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected MedicalRecord(){}
 public MedicalRecord(Patient p,Doctor d,String diagnosis,String treatment,String prescription,String notes){patient=p;doctor=d;this.diagnosis=diagnosis;this.treatment=treatment;this.prescription=prescription;this.notes=notes;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public Doctor getDoctor(){return doctor;} public String getDiagnosis(){return diagnosis;} public String getTreatment(){return treatment;} public String getPrescription(){return prescription;} public String getNotes(){return notes;} public Instant getCreatedAt(){return createdAt;}
 public void update(String d,String t,String p,String n){diagnosis=d;treatment=t;prescription=p;notes=n;}
}
