package com.ecompilot.repository;

import com.ecompilot.entity.StockSyncConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockSyncConfigRepository extends JpaRepository<StockSyncConfig, Long> {
    List<StockSyncConfig> findByMerchantIdAndIsActiveTrue(Long merchantId);
}
