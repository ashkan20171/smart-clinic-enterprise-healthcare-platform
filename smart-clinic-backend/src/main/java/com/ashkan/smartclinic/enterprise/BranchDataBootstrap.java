package com.ashkan.smartclinic.enterprise;

import jakarta.persistence.EntityManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BranchDataBootstrap implements CommandLineRunner {
    private final BranchRepository branches; private final EntityManager entityManager;
    public BranchDataBootstrap(BranchRepository branches, EntityManager entityManager) { this.branches=branches; this.entityManager=entityManager; }
    @Override @Transactional public void run(String... args) {
        Branch main = branches.findAll().stream().filter(b -> "DEFAULT".equalsIgnoreCase(b.getCode())).findFirst().orElseGet(() -> branches.save(new Branch("Main Clinic", "DEFAULT", null, null)));
        // Existing single-clinic data is migrated into the default branch once; new records are assigned by the authenticated scope.
        entityManager.createNativeQuery("update patients set branch_id = :branchId where branch_id is null").setParameter("branchId", main.getId()).executeUpdate();
        entityManager.createNativeQuery("update doctors set branch_id = :branchId where branch_id is null").setParameter("branchId", main.getId()).executeUpdate();
        entityManager.createNativeQuery("update medicines set branch_id = :branchId where branch_id is null").setParameter("branchId", main.getId()).executeUpdate();
    }
}
