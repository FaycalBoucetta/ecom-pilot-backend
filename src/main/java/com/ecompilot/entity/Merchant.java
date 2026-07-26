package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "merchants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "store_name", unique = true, nullable = false)
    private String storeName;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(name = "plan_type", length = 50)
    private String planType = "FREE";

    @Column(name = "is_verified")
    private Boolean isVerified = false;

    @Column(name = "usd_to_dzd_rate", precision = 8, scale = 2)
    private BigDecimal usdToDzdRate = new BigDecimal("240.00");

    @Column(name = "delivery_sync_mode", length = 20)
    private String deliverySyncMode = "MODE_1"; // MODE_1 or MODE_2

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
