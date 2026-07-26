package com.ecompilot.repository;

import com.ecompilot.entity.DeliveryAssignmentLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeliveryAssignmentLogRepository extends JpaRepository<DeliveryAssignmentLog, Long> {
    List<DeliveryAssignmentLog> findByOrderIdOrderByCreatedAtDesc(Long orderId);
}
