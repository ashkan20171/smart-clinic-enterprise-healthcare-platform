package com.ashkan.smartclinic.notification;
import com.ashkan.smartclinic.patient.Patient;import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="patient_feedback",indexes=@Index(name="idx_feedback_created",columnList="created_at"))
public class PatientFeedback {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="patient_id",nullable=false) private Patient patient;
 @Column(nullable=false) private int rating;
 @Column(length=2000) private String comment;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected PatientFeedback(){}
 public PatientFeedback(Patient patient,int rating,String comment){this.patient=patient;this.rating=rating;this.comment=comment;}
 public Long getId(){return id;} public Long getPatientId(){return patient.getId();} public String getPatientName(){return patient.getFullName();} public int getRating(){return rating;} public String getComment(){return comment;} public Instant getCreatedAt(){return createdAt;}
}
