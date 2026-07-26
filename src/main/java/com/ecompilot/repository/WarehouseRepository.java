package com.ecompilot.repository;

import com.ecompilot.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    List<Warehouse> findByMerchantId(Long merchantId);
    Optional<Warehouse> findFirstByMerchantIdAndIsDefaultTrue(Long merchantId);
}
