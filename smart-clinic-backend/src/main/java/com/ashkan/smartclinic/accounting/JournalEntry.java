package com.ashkan.smartclinic.accounting;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="journal_entries", indexes={@Index(name="idx_journal_branch_date",columnList="branch_id,entry_date"),@Index(name="idx_journal_source",columnList="source_type,source_id")})
public class JournalEntry {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="branch_id") private Long branchId;
    @Column(name="entry_date",nullable=false) private LocalDate entryDate;
    @Column(nullable=false,length=240) private String description;
    @Column(length=120) private String reference;
    @Column(name="source_type",nullable=false,length=32) private String sourceType;
    @Column(name="source_id") private Long sourceId;
    @Column(name="created_by",nullable=false,length=120) private String createdBy;
    @Column(name="posted_at",nullable=false,updatable=false) private Instant postedAt=Instant.now();
    @OneToMany(mappedBy="entry",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER)
    @OrderBy("id ASC") private List<JournalLine> lines=new ArrayList<>();
    protected JournalEntry() { }
    public JournalEntry(Long branchId,LocalDate entryDate,String description,String reference,String sourceType,Long sourceId,String createdBy){
        this.branchId=branchId;this.entryDate=entryDate;this.description=description;this.reference=reference;this.sourceType=sourceType;this.sourceId=sourceId;this.createdBy=createdBy;
    }
    public void addLine(JournalLine line){lines.add(line);line.setEntry(this);}
    public Long getId(){return id;} public Long getBranchId(){return branchId;} public LocalDate getEntryDate(){return entryDate;}
    public String getDescription(){return description;} public String getReference(){return reference;} public String getSourceType(){return sourceType;}
    public Long getSourceId(){return sourceId;} public String getCreatedBy(){return createdBy;} public Instant getPostedAt(){return postedAt;} public List<JournalLine> getLines(){return lines;}
}
