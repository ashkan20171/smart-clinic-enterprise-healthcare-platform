package com.ashkan.smartclinic.notification;
import org.springframework.data.domain.*;import org.springframework.data.jpa.repository.JpaRepository;import java.time.Instant;import java.util.*;
public interface NotificationRepository extends JpaRepository<NotificationMessage,Long>{
 List<NotificationMessage> findTop100ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(NotificationStatus status,Instant now);
 Page<NotificationMessage> findAllByOrderByCreatedAtDesc(Pageable pageable);
 Page<NotificationMessage> findByBranchIdOrderByCreatedAtDesc(Long branchId,Pageable pageable);
}
