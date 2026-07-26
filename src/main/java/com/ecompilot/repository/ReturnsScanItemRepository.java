package com.ecompilot.repository;

import com.ecompilot.entity.ReturnsScanItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReturnsScanItemRepository extends JpaRepository<ReturnsScanItem, Long> {
    List<ReturnsScanItem> findBySessionId(Long sessionId);
}
