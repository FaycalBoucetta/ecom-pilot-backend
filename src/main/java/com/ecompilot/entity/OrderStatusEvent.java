package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_status_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "previous_sub_status", length = 50)
    private String previousSubStatus;

    @Column(name = "new_sub_status", nullable = false, length = 50)
    private String newSubStatus;

    @Column(name = "previous_order_type", length = 50)
    private String previousOrderType;

    @Column(name = "new_order_type", nullable = false, length = 50)
    private String newOrderType;

    @Column(name = "changed_by_type", length = 20)
    private String changedByType; // AGENT, SYSTEM, ADMIN

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_user_id")
    private User changedByUser;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
