package com.ecompilot.repository;

import com.ecompilot.entity.ReturnsScanSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReturnsScanSessionRepository extends JpaRepository<ReturnsScanSession, Long> {
    List<ReturnsScanSession> findByMerchantId(Long merchantId);
}
