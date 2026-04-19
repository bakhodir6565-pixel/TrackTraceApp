package com.example.tracktrace.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "production_order_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"production_order_id", "product_id"}))
@Getter @Setter @NoArgsConstructor
public class ProductionOrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) @JoinColumn(name = "production_order_id")
    @JsonIgnore
    private ProductionOrder productionOrder;

    @ManyToOne(optional = false) @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private Long quantityUnits;
}