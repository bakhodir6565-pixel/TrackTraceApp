package com.example.tracktrace.repository;

import com.example.tracktrace.entity.AslOutbox;
import com.example.tracktrace.enums.AslOutboxStatus;
import com.example.tracktrace.enums.AslReportType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AslOutboxRepository extends JpaRepository<AslOutbox, Long> {
    Optional<AslOutbox> findByTaskIdAndReportType(Long taskId, AslReportType reportType);

    List<AslOutbox> findByStatusInAndNextRetryAtLessThanEqualOrderByIdAsc(
            List<AslOutboxStatus> statuses,
            OffsetDateTime now,
            Pageable pageable
    );
}