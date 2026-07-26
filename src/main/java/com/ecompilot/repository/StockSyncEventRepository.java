package com.ecompilot.repository;

import com.ecompilot.entity.StockSyncEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockSyncEventRepository extends JpaRepository<StockSyncEvent, Long> {
    
    @Query("SELECT e FROM StockSyncEvent e WHERE e.status = 'FAILED' AND e.retryCount < :maxRetries AND e.createdAt <= :beforeTime")
    List<StockSyncEvent> findFailedEventsEligibleForRetry(Integer maxRetries, LocalDateTime beforeTime);
}
