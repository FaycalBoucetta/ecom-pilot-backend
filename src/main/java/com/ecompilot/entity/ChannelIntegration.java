package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "channel_integrations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"merchant_id", "channel_type"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChannelIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "channel_type", nullable = false, length = 50)
    private String channelType; // SHOPIFY, WOOCOMMERCE, YOUCAN, FACEBOOK, TIKTOK

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String credentials; // Encrypted JSON

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_sync_at")
    private LocalDateTime lastSyncAt;

    @Column(name = "orders_synced_today")
    @Builder.Default
    private Integer ordersSyncedToday = 0;

    @Column(name = "error_log", columnDefinition = "TEXT")
    private String errorLog;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
