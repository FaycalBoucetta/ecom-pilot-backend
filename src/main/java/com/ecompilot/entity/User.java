package com.ecompilot.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_users", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"merchant_id", "email"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(nullable = false)
    private String email;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, length = 50)
    private String role; // ADMIN, MANAGER, AGENT, DELIVERY_AGENT, MARKETER

    @Column(length = 2000)
    private String permissions; // JSON string for { 'orders': 'write' }

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Builder.Default
    @Column(name = "first_login")
    private Boolean firstLogin = true;

    @Builder.Default
    @Column(name = "availability_status", length = 20)
    private String availabilityStatus = "OFFLINE"; // ONLINE, OFFLINE, ON_BREAK

    @Builder.Default
    @Column(name = "language_pref", length = 10)
    private String languagePref = "fr";

    @Column(length = 1000)
    private String wilayas; // Comma separated list of wilayas or "Toutes"

    @Builder.Default
    @Column(name = "profit_per_delivery", precision = 10, scale = 2)
    private BigDecimal profitPerDelivery = BigDecimal.ZERO;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
