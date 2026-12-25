package com.ashkan.smartclinic.pharmacy;
import jakarta.persistence.*;
@Entity @Table(name="prescription_items")
public class PrescriptionItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="prescription_id") private Prescription prescription;
 @ManyToOne(optional=false) @JoinColumn(name="medicine_id") private Medicine medicine;
 @Column(nullable=false) private int quantity;
 @Column(nullable=false,length=160) private String dosage;
 @Column(length=240) private String instructions;
 protected PrescriptionItem(){}
 public PrescriptionItem(Medicine medicine,int quantity,String dosage,String instructions){this.medicine=medicine;this.quantity=quantity;this.dosage=dosage;this.instructions=instructions;}
 void setPrescription(Prescription p){prescription=p;}
 public Long getId(){return id;} public Medicine getMedicine(){return medicine;} public int getQuantity(){return quantity;} public String getDosage(){return dosage;} public String getInstructions(){return instructions;}
}
