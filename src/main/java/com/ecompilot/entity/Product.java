package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(nullable = false)
    private String name;

    @Column(name = "product_type", nullable = false, length = 20)
    private String productType; // SIMPLE, VARIABLE

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(length = 100)
    private String sku; // For SIMPLE only

    @Column(name = "purchase_price", precision = 12, scale = 2)
    private BigDecimal purchasePrice; // For SIMPLE only

    @Column(name = "selling_price", precision = 12, scale = 2)
    private BigDecimal sellingPrice; // For SIMPLE only

    @Column(name = "low_stock_threshold")
    private Integer lowStockThreshold = 5;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "default_courier", length = 50)
    private String defaultCourier; // Yalidine, Noest, ZR Express, NONE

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
