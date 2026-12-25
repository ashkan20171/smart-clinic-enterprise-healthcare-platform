package com.ashkan.smartclinic.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FinanceBudgetRepository extends JpaRepository<FinanceBudget, Long> {
    List<FinanceBudget> findByBranchIdOrderByPeriodStartDesc(Long branchId);
    List<FinanceBudget> findByBranchIdIsNullOrderByPeriodStartDesc();
    Optional<FinanceBudget> findByIdAndBranchId(Long id, Long branchId);
}
