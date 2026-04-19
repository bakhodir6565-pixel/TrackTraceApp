package com.example.tracktrace.entity;

import com.example.tracktrace.enums.AlertLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "alert_events")
@Getter @Setter @NoArgsConstructor
public class AlertEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertLevel level;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private boolean acknowledged = false;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    private OffsetDateTime acknowledgedAt;
}