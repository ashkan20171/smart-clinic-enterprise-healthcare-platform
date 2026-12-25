package com.ashkan.smartclinic.management;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ManagementGoalRepository extends JpaRepository<ManagementGoal, Long> {
    List<ManagementGoal> findByBranchIdOrderByPeriodStartDesc(Long branchId);
    List<ManagementGoal> findByBranchIdIsNullOrderByPeriodStartDesc();
}
