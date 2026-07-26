package com.ecompilot.repository;

import com.ecompilot.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByMerchantId(Long merchantId);
    Page<Order> findByMerchantId(Long merchantId, Pageable pageable);
    Page<Order> findByMerchantIdAndOrderType(Long merchantId, String orderType, Pageable pageable);
    List<Order> findByMerchantIdAndClientPhoneContaining(Long merchantId, String phone);
    List<Order> findByMerchantIdAndAssignedAgentId(Long merchantId, Long agentId);

    // Agent stats queries
    List<Order> findByAssignedAgentId(Long agentId);
    long countByAssignedAgentId(Long agentId);
    long countByAssignedAgentIdAndOrderType(Long agentId, String orderType);
    long countByAssignedAgentIdAndSubStatus(Long agentId, String subStatus);
    Page<Order> findByAssignedAgentIdOrderByCreatedAtDesc(Long agentId, Pageable pageable);

    @org.springframework.data.jpa.repository.Query("SELECT o.wilaya, COUNT(o) FROM Order o WHERE o.assignedAgent.id = :agentId GROUP BY o.wilaya ORDER BY COUNT(o) DESC")
    List<Object[]> countByAgentGroupByWilaya(@org.springframework.data.repository.query.Param("agentId") Long agentId);
}
