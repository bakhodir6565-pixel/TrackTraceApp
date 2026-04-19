package com.example.tracktrace.entity;

import com.example.tracktrace.enums.SessionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "operator_sessions")
@Getter @Setter @NoArgsConstructor
public class OperatorSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private OperatorUser operator;

    @ManyToOne(optional = false)
    private Station station;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(nullable = false)
    private OffsetDateTime startedAt = OffsetDateTime.now();

    private OffsetDateTime pausedAt;
    private OffsetDateTime resumedAt;
    private OffsetDateTime endedAt;
}