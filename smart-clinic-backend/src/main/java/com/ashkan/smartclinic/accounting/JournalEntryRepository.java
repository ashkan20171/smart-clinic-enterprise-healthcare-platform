package com.ashkan.smartclinic.accounting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;
public interface JournalEntryRepository extends JpaRepository<JournalEntry,Long>{
 List<JournalEntry> findByEntryDateBetweenOrderByEntryDateDescPostedAtDesc(LocalDate start,LocalDate end);
 List<JournalEntry> findByBranchIdAndEntryDateBetweenOrderByEntryDateDescPostedAtDesc(Long branchId,LocalDate start,LocalDate end);
 Optional<JournalEntry> findByIdAndBranchId(Long id,Long branchId);
 boolean existsBySourceTypeAndSourceId(String sourceType,Long sourceId);
 Optional<JournalEntry> findFirstBySourceTypeAndSourceId(String sourceType,Long sourceId);
}
