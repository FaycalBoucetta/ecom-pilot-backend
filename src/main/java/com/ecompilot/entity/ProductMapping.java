package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_mappings", indexes = {
    @Index(name = "idx_mapping_internal_product", columnList = "internal_product_id"),
    @Index(name = "idx_mapping_config", columnList = "config_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductMapping {

    @Id
    @Column(name = "sku", nullable = false, length = 100)
    private String sku; // Using SKU as the primary key

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internal_product_id", nullable = false)
    private ProductVariant internalProduct;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "config_id", nullable = false)
    private StockSyncConfig config;

    @Column(name = "external_id", nullable = false, length = 100)
    private String externalId; // WooCommerce variation_id or Shopify inventory_item_id

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
