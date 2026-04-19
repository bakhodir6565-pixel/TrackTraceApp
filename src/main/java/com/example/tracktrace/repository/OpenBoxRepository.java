package com.example.tracktrace.repository;

import com.example.tracktrace.entity.OpenBox;
import com.example.tracktrace.enums.OpenBoxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OpenBoxRepository extends JpaRepository<OpenBox, Long> {
    Optional<OpenBox> findByTaskIdAndOperatorIdAndStationIdAndStatus(
            Long taskId, Long operatorId, Long stationId, OpenBoxStatus status
    );
}