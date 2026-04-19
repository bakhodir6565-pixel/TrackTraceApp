package com.example.tracktrace.repository;

import com.example.tracktrace.entity.OperatorSession;
import com.example.tracktrace.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperatorSessionRepository extends JpaRepository<OperatorSession, Long> {
    Optional<OperatorSession> findByStationIdAndStatus(Long stationId, SessionStatus status);
    Optional<OperatorSession> findByOperatorIdAndStatus(Long operatorId, SessionStatus status);
}