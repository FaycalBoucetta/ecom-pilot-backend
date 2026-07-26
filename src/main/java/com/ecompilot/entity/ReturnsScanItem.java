package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "returns_scan_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnsScanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ReturnsScanSession session;

    @Column(name = "tracking_barcode", nullable = false, length = 100)
    private String trackingBarcode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order matchedOrder;

    @Column(name = "scan_state", nullable = false, length = 30)
    private String scanState; // scanned | unexpected | missing

    @Column(name = "restock_status", nullable = false, length = 30)
    private String restockStatus = "pending"; // pending | restocked

    @Column(name = "scanned_at")
    private LocalDateTime scannedAt;

    @PrePersist
    protected void onCreate() {
        scannedAt = LocalDateTime.now();
    }
}
