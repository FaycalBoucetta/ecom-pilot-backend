package com.ecompilot.repository;

import com.ecompilot.entity.OrderStatusEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderStatusEventRepository extends JpaRepository<OrderStatusEvent, Long> {
    List<OrderStatusEvent> findByOrderIdOrderByCreatedAtDesc(Long orderId);
}
