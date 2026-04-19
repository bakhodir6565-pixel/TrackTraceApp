package com.example.tracktrace.entity;

import com.example.tracktrace.enums.OpenBoxStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "open_boxes")
@Getter @Setter @NoArgsConstructor
public class OpenBox {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Task task;

    @ManyToOne(optional = false)
    private OperatorUser operator;

    @ManyToOne(optional = false)
    private Station station;

    @Column(nullable = false)
    private Integer goodUnits = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OpenBoxStatus status = OpenBoxStatus.OPEN;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    private OffsetDateTime closedAt;
}