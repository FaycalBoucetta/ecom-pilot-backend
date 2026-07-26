package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_integrations", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"merchant_id", "partner_type"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "partner_type", nullable = false, length = 50)
    private String partnerType; // YALIDINE, NOEST, ZR_EXPRESS

    @Column(name = "api_token", length = 500)
    private String apiToken;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String config;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
