package com.example.tracktrace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "boxes", uniqueConstraints = @UniqueConstraint(columnNames = "boxCode"))
@Getter @Setter @NoArgsConstructor
public class Box {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 400)
    private String boxCode;

    @Column(nullable = false, length = 14)
    private String gtin;

    @ManyToOne(optional = false)
    private Task task;

    @ManyToOne(optional = false)
    private OperatorUser operator;

    @ManyToOne(optional = false)
    private Station station;

    @ManyToOne
    private Pallet pallet;

    @Column(nullable = false)
    private Integer unitCount;

    @Column(nullable = false)
    private OffsetDateTime closedAt = OffsetDateTime.now();
}