package com.example.tracktrace.repository;

import com.example.tracktrace.entity.ProductionOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductionOrderItemRepository extends JpaRepository<ProductionOrderItem, Long> {
    Optional<ProductionOrderItem> findByProductionOrderIdAndProductId(Long productionOrderId, Long productId);
}