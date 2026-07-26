package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id") // Nullable for simple products
    private ProductVariant variant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Column(name = "movement_type", nullable = false, length = 50)
    private String movementType; // sale, return, stock-in, adjustment, transfer

    @Column(nullable = false)
    private Integer quantity; // positive = in, negative = out

    @Column(name = "reference_type", length = 50)
    private String referenceType; // ORDER, PURCHASE_ORDER, MANUAL

    @Column(name = "reference_id")
    private Long referenceId; // Order ID or PO ID

    @Column(name = "line_item_id")
    private Long lineItemId; // For sale/return types

    @Column(name = "triggered_by", length = 100)
    private String triggeredBy; // user_id or 'order_confirmation', 'scan_session', etc.

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
