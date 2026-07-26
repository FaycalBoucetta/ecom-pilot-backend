package com.ecompilot.repository;

import com.ecompilot.entity.ProductMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductMappingRepository extends JpaRepository<ProductMapping, String> {
    Optional<ProductMapping> findBySkuAndConfigId(String sku, Long configId);
    Optional<ProductMapping> findByInternalProductIdAndConfigId(Long internalProductId, Long configId);
}
