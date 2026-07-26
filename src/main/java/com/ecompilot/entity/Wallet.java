package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"merchant_id", "delivery_partner"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "delivery_partner", nullable = false, length = 50)
    private String deliveryPartner; // YALIDINE, NOEST, ZR_EXPRESS, INTERNAL

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "pending_balance", nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal pendingBalance = BigDecimal.ZERO;

    @Column(name = "last_updated_at")
    private LocalDateTime lastUpdatedAt;

    @PreUpdate
    protected void onUpdate() { lastUpdatedAt = LocalDateTime.now(); }

    @PrePersist
    protected void onCreate() { lastUpdatedAt = LocalDateTime.now(); }
}
