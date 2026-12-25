package com.ashkan.smartclinic.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(LocalDate start, LocalDate end);
    List<Expense> findByBranchIdAndExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(Long branchId, LocalDate start, LocalDate end);
    Optional<Expense> findByIdAndBranchId(Long id, Long branchId);
    @Query("select coalesce(sum(e.amount),0) from Expense e where e.expenseDate>=:start and e.expenseDate<=:end")
    BigDecimal sumBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("select coalesce(sum(e.amount),0) from Expense e where e.branchId=:branchId and e.expenseDate>=:start and e.expenseDate<=:end")
    BigDecimal sumBetweenForBranch(@Param("branchId") Long branchId, @Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("select coalesce(sum(e.amount),0) from Expense e where e.category=:category and e.expenseDate>=:start and e.expenseDate<=:end")
    BigDecimal sumCategoryBetween(@Param("category") ExpenseCategory category, @Param("start") LocalDate start, @Param("end") LocalDate end);
    @Query("select coalesce(sum(e.amount),0) from Expense e where e.branchId=:branchId and e.category=:category and e.expenseDate>=:start and e.expenseDate<=:end")
    BigDecimal sumCategoryBetweenForBranch(@Param("branchId") Long branchId, @Param("category") ExpenseCategory category, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
