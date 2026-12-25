package com.ashkan.smartclinic.notification;
import org.springframework.data.domain.*;import org.springframework.data.jpa.repository.JpaRepository;
public interface PatientFeedbackRepository extends JpaRepository<PatientFeedback,Long>{Page<PatientFeedback> findAllByOrderByCreatedAtDesc(Pageable pageable);}
