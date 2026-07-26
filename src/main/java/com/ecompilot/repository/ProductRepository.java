package com.ecompilot.repository;

import com.ecompilot.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByMerchantId(Long merchantId);
    List<Product> findByMerchantIdAndIsActiveTrue(Long merchantId);
}
