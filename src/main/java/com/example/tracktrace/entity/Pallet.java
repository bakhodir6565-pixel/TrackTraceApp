package com.example.tracktrace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "pallets", uniqueConstraints = @UniqueConstraint(columnNames = "sscc"))
@Getter @Setter @NoArgsConstructor
public class Pallet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 18)
    private String sscc;

    @ManyToOne(optional = false)
    private Task task;

    @Column(nullable = false)
    private Integer boxCount;

    @Column(nullable = false)
    private OffsetDateTime closedAt = OffsetDateTime.now();
}