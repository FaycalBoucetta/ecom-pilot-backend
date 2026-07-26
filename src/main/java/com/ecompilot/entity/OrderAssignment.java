package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private User agent;

    @Column(name = "assignment_type", length = 20)
    private String assignmentType; // AUTO, MANUAL

    @Column(name = "assignment_rule", length = 100)
    private String assignmentRule; // ROUND_ROBIN, ZONE_BASED, CUSTOM

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reassigned_from_id")
    private User reassignedFrom;

    @Column(name = "assigned_at", updatable = false)
    private LocalDateTime assignedAt;

    @PrePersist
    protected void onCreate() {
        assignedAt = LocalDateTime.now();
    }
}
