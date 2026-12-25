package com.ashkan.smartclinic.billing;
import org.springframework.data.jpa.repository.JpaRepository; import java.time.LocalDate; import java.util.*;
public interface InsuranceProviderRepository extends JpaRepository<InsuranceProvider,Long>{boolean existsByNameIgnoreCase(String name);}
