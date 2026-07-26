package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_sync_events", indexes = {
    @Index(name = "idx_stock_event_status", columnList = "status"),
    @Index(name = "idx_stock_event_sku", columnList = "sku")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockSyncEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "config_id", nullable = false)
    private StockSyncConfig config;

    @Column(nullable = false, length = 100)
    private String sku;

    @Column(nullable = false, length = 20)
    private String status; // SUCCESS, FAILED, PENDING

    @Column(name = "trigger_event", nullable = false, length = 50)
    private String triggerEvent; // e.g., Order, Return, Manual

    @Column(name = "quantity_pushed", nullable = false)
    private Integer quantityPushed;

    @Column(name = "request_payload", columnDefinition = "TEXT")
    private String requestPayload; // JSON string

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
