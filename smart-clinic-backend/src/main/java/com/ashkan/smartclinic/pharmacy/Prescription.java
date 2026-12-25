package com.ashkan.smartclinic.pharmacy;
import com.ashkan.smartclinic.patient.Patient;
import com.ashkan.smartclinic.doctor.Doctor;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity @Table(name="prescriptions")
public class Prescription {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="patient_id") private Patient patient;
 @ManyToOne(optional=false) @JoinColumn(name="doctor_id") private Doctor doctor;
 @Column(length=1200) private String notes;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 @OneToMany(mappedBy="prescription",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) private List<PrescriptionItem> items=new ArrayList<>();
 protected Prescription(){}
 public Prescription(Patient p,Doctor d,String notes){patient=p;doctor=d;this.notes=notes;}
 public void addItem(PrescriptionItem item){items.add(item);item.setPrescription(this);}
 public void setStatus(String status){this.status=status;}
 public Long getId(){return id;} public Patient getPatient(){return patient;} public Doctor getDoctor(){return doctor;} public String getNotes(){return notes;} public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public List<PrescriptionItem> getItems(){return Collections.unmodifiableList(items);}
}
