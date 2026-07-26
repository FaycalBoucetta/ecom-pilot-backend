package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipping_labels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", unique = true, nullable = false)
    private Order order;

    @Column(name = "delivery_partner", nullable = false, length = 50)
    private String deliveryPartner; // YALIDINE, NOEST, ZR_EXPRESS

    @Column(name = "tracking_code", unique = true, nullable = false)
    private String trackingCode;

    @Column(name = "label_pdf_url", length = 500)
    private String labelPdfUrl;

    @Column(name = "shipment_id_external")
    private String shipmentIdExternal;

    @Column(name = "cod_amount", precision = 12, scale = 2)
    private BigDecimal codAmount;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
