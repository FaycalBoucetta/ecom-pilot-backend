package com.ecompilot.repository;

import com.ecompilot.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByProductId(Long productId);
    List<StockMovement> findByVariantId(Long variantId);
    List<StockMovement> findByProductIdAndWarehouseId(Long productId, Long warehouseId);
    List<StockMovement> findByVariantIdAndWarehouseId(Long variantId, Long warehouseId);

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM StockMovement s WHERE s.product.id = :productId AND s.variant IS NULL")
    Integer sumQuantityByProductId(@Param("productId") Long productId);

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM StockMovement s WHERE s.variant.id = :variantId")
    Integer sumQuantityByVariantId(@Param("variantId") Long variantId);

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM StockMovement s WHERE s.product.id = :productId AND s.warehouse.id = :warehouseId AND s.variant IS NULL")
    Integer sumQuantityByProductIdAndWarehouseId(@Param("productId") Long productId, @Param("warehouseId") Long warehouseId);

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM StockMovement s WHERE s.variant.id = :variantId AND s.warehouse.id = :warehouseId")
    Integer sumQuantityByVariantIdAndWarehouseId(@Param("variantId") Long variantId, @Param("warehouseId") Long warehouseId);
}
