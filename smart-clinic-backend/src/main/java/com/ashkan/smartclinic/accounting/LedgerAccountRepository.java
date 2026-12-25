package com.ashkan.smartclinic.accounting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface LedgerAccountRepository extends JpaRepository<LedgerAccount,Long>{Optional<LedgerAccount> findByCode(String code);List<LedgerAccount> findAllByOrderByCodeAsc();}
