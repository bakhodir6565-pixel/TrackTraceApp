package com.example.tracktrace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "unit_assignments", uniqueConstraints = @UniqueConstraint(columnNames = "unitCode"))
@Getter @Setter @NoArgsConstructor
public class UnitAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 400)
    private String unitCode;

    @Column(nullable = false, length = 14)
    private String gtin;

    @ManyToOne(optional = false)
    private Task task;

    @ManyToOne(optional = false)
    private OperatorUser operator;

    @ManyToOne(optional = false)
    private Station station;

    @ManyToOne(optional = false)
    private OpenBox openBox;

    @ManyToOne
    private Box box;

    @Column(nullable = false)
    private OffsetDateTime scannedAt = OffsetDateTime.now();
}