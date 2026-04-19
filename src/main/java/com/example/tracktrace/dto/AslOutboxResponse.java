package com.example.tracktrace.dto;

import com.example.tracktrace.entity.AslOutbox;
import com.example.tracktrace.enums.AslOutboxStatus;
import com.example.tracktrace.enums.AslReportType;

import java.time.OffsetDateTime;

public record AslOutboxResponse(
        Long id,
        Long taskId,
        AslReportType reportType,
        AslOutboxStatus status,
        Integer retryCount,
        Integer maxRetries,
        String lastError,
        OffsetDateTime nextRetryAt,
        OffsetDateTime createdAt,
        OffsetDateTime sentAt
) {
    public static AslOutboxResponse from(AslOutbox o) {
        return new AslOutboxResponse(
                o.getId(),
                o.getTask().getId(),
                o.getReportType(),
                o.getStatus(),
                o.getRetryCount(),
                o.getMaxRetries(),
                o.getLastError(),
                o.getNextRetryAt(),
                o.getCreatedAt(),
                o.getSentAt()
        );
    }
}