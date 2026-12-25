package com.ashkan.smartclinic.clinical;

import com.ashkan.smartclinic.patient.Patient;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="patient_documents")
public class PatientDocument {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="patient_id",nullable=false) private Patient patient;
 @Column(nullable=false,length=180) private String originalName;
 @Column(nullable=false,length=100) private String contentType;
 @Column(nullable=false,length=80,unique=true) private String storageKey;
 @Column(nullable=false) private long sizeBytes;
 @Column(nullable=false,length=80) private String category;
 @Column(nullable=false,length=80) private String uploadedBy;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected PatientDocument(){}
 public PatientDocument(Patient p,String name,String type,String key,long size,String category,String by){patient=p;originalName=name;contentType=type;storageKey=key;sizeBytes=size;this.category=category;uploadedBy=by;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public String getOriginalName(){return originalName;} public String getContentType(){return contentType;} public String getStorageKey(){return storageKey;} public long getSizeBytes(){return sizeBytes;} public String getCategory(){return category;} public String getUploadedBy(){return uploadedBy;} public Instant getCreatedAt(){return createdAt;}
}
