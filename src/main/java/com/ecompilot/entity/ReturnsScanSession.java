package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "returns_scan_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnsScanSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(name = "delivery_partner", nullable = false, length = 100)
    private String deliveryPartner; // Yalidine | Noest | ZR Express

    @Column(name = "expected_return_count")
    private Integer expectedReturnCount;

    @Column(name = "status", nullable = false, length = 30)
    private String status = "in_progress"; // in_progress | validated | disputed

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by")
    private User validatedBy;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReturnsScanItem> scannedOrders = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
