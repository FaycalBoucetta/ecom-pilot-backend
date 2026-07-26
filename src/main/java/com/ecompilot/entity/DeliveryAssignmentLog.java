package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_assignment_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAssignmentLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "reference_product_id")
    private Long referenceProductId;

    @Column(name = "assigned_courier", length = 50)
    private String assignedCourier;

    @Column(name = "result_status", length = 50)
    private String resultStatus; // SUCCESS, FAILED, MANUAL_REQUIRED

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
