package com.ecompilot.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "agent_zones", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "wilaya_code"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "wilaya_code", nullable = false, length = 50)
    private String wilayaCode;
}
