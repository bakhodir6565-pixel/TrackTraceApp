package com.example.tracktrace.entity;

import com.example.tracktrace.enums.QuantityMode;
import com.example.tracktrace.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "tasks", uniqueConstraints = @UniqueConstraint(columnNames = "taskCode"))
@Getter @Setter @NoArgsConstructor
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String taskCode;

    @ManyToOne(optional = false)
    private ProductionOrder productionOrder;

    @ManyToOne(optional = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuantityMode quantityMode;

    @Column(nullable = false)
    private Long plannedQuantity;

    @Column(nullable = false)
    private Long reservedUnits;

    @Column(nullable = false)
    private Long producedUnits = 0L;

    @Column(nullable = false)
    private Long producedBoxes = 0L;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.DRAFT;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
}