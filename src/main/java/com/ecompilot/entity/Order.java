package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "external_order_id")
    private String externalOrderId;

    @Column(name = "source_channel", length = 100)
    private String sourceChannel; // SHOPIFY, FACEBOOK, MANUAL, etc.

    @Column(name = "client_name", nullable = false)
    private String clientName;

    @Column(name = "client_phone", nullable = false, length = 20)
    private String clientPhone;

    @Column(name = "client_address", columnDefinition = "TEXT")
    private String clientAddress;

    @Column(length = 100)
    private String wilaya;

    @Column(length = 100)
    private String commune;

    @Column(name = "delivery_type", length = 50)
    private String deliveryType; // DOMICILE, STOP_DESK

    @Column(name = "delivery_partner", length = 100)
    private String deliveryPartner;

    @Builder.Default
    @Column(name = "delivery_price", precision = 12, scale = 2)
    private BigDecimal deliveryPrice = BigDecimal.ZERO;

    @Column(name = "delivery_notes", columnDefinition = "TEXT")
    private String deliveryNotes;

    @Builder.Default
    @Column(name = "order_type", length = 50)
    private String orderType = "NEW"; // NEW, PENDING, CONFIRMED, FOLLOW, CANCELLED, COMPLETED

    @Builder.Default
    @Column(name = "sub_status", length = 50)
    private String subStatus = "new";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "internal_note", columnDefinition = "TEXT")
    private String internalNote;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    @Column(name = "is_duplicate_flagged")
    private Boolean isDuplicateFlagged = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_order_id")
    private Order originalOrder;

    @Column(name = "dispatch_status", length = 50)
    private String dispatchStatus; // PENDING, AUTO_ASSIGNED, REQUIRES_MANUAL, LABEL_FAILED

    @Column(name = "tracking_code", length = 100)
    private String trackingCode;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLineItem> lineItems = new ArrayList<>();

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
