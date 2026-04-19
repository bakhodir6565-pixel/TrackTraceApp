package com.example.tracktrace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(columnNames = "gtin"))
@Getter @Setter @NoArgsConstructor
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(nullable = false, length = 14)
    private String gtin;

    @Column(nullable = false)
    private Integer unitsPerBox;

    @Column(nullable = false)
    private Integer boxesPerPallet;

    private Integer expiryDays;
}