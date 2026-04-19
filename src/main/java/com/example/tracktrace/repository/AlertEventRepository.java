package com.example.tracktrace.repository;

import com.example.tracktrace.entity.AlertEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertEventRepository extends JpaRepository<AlertEvent, Long> {
    Page<AlertEvent> findByAcknowledgedOrderByCreatedAtDesc(boolean acknowledged, Pageable pageable);
    Page<AlertEvent> findAllByOrderByCreatedAtDesc(Pageable pageable);
}