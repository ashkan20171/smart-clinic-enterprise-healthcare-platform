package com.ashkan.smartclinic.clinical;
import com.ashkan.smartclinic.patient.Patient;
import com.ashkan.smartclinic.doctor.Doctor;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="clinical_referrals")
public class ClinicalReferral {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="patient_id") private Patient patient;
 @ManyToOne(optional=false) @JoinColumn(name="from_doctor_id") private Doctor fromDoctor;
 @ManyToOne(optional=false) @JoinColumn(name="to_doctor_id") private Doctor toDoctor;
 @Column(nullable=false,length=1200) private String reason;
 @Column(nullable=false,length=24) private String status="PENDING";
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected ClinicalReferral(){}
 public ClinicalReferral(Patient p,Doctor from,Doctor to,String reason){patient=p;fromDoctor=from;toDoctor=to;this.reason=reason;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public Doctor getFromDoctor(){return fromDoctor;} public Doctor getToDoctor(){return toDoctor;} public String getReason(){return reason;} public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;}
 public void setStatus(String s){status=s;}
}
