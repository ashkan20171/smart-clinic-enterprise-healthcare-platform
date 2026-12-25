package com.ashkan.smartclinic.pharmacy;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="stock_movements", indexes=@Index(name="idx_stock_movement_created",columnList="created_at"))
public class StockMovement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="medicine_id") private Medicine medicine;
 @Column(nullable=false,length=16) private String movementType;
 @Column(nullable=false) private int quantity;
 @Column(length=240) private String note;
 @Column(nullable=false,length=120) private String performedBy;
 @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
 protected StockMovement(){}
 public StockMovement(Medicine m,String type,int quantity,String note,String by){medicine=m;movementType=type;this.quantity=quantity;this.note=note;performedBy=by;}
 public Long getId(){return id;} public Medicine getMedicine(){return medicine;} public String getMovementType(){return movementType;} public int getQuantity(){return quantity;} public String getNote(){return note;} public String getPerformedBy(){return performedBy;} public Instant getCreatedAt(){return createdAt;}
}
