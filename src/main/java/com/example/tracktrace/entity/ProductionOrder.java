package com.example.tracktrace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "production_orders", uniqueConstraints = @UniqueConstraint(columnNames = "orderNumber"))
@Getter @Setter @NoArgsConstructor
public class ProductionOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String orderNumber;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();
}