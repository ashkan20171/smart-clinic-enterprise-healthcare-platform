package com.ashkan.smartclinic.clinical;
import com.ashkan.smartclinic.patient.Patient;
import com.ashkan.smartclinic.doctor.Doctor;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="lab_results")
public class LabResult {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="patient_id") private Patient patient;
 @ManyToOne(optional=false) @JoinColumn(name="ordered_by_doctor_id") private Doctor orderedBy;
 @Column(nullable=false,length=160) private String testName;
 @Column(length=120) private String resultValue;
 @Column(length=80) private String unit;
 @Column(length=160) private String referenceRange;
 @Column(nullable=false,length=24) private String status;
 @Column(length=2000) private String notes;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected LabResult(){}
 public LabResult(Patient p,Doctor d,String name,String value,String unit,String range,String status,String notes){patient=p;orderedBy=d;testName=name;resultValue=value;this.unit=unit;referenceRange=range;this.status=status;this.notes=notes;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public Doctor getOrderedBy(){return orderedBy;} public String getTestName(){return testName;} public String getResultValue(){return resultValue;} public String getUnit(){return unit;} public String getReferenceRange(){return referenceRange;} public String getStatus(){return status;} public String getNotes(){return notes;} public Instant getCreatedAt(){return createdAt;}
}
