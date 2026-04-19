package com.example.tracktrace.repository;

import com.example.tracktrace.entity.Task;
import com.example.tracktrace.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Optional<Task> findByStatus(TaskStatus status);

    @Query("select coalesce(sum(t.reservedUnits), 0) from Task t " +
            "where t.productionOrder.id = :orderId and t.product.id = :productId and t.status <> 'CANCELLED'")
    Long sumReservedUnits(Long orderId, Long productId);
}