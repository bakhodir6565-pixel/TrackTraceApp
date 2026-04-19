package com.example.tracktrace.entity;

import com.example.tracktrace.enums.AslOutboxStatus;
import com.example.tracktrace.enums.AslReportType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "asl_outbox",
        uniqueConstraints = @UniqueConstraint(columnNames = {"task_id", "reportType"}))
@Getter @Setter @NoArgsConstructor
public class AslOutbox {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Task task;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AslReportType reportType = AslReportType.AGGREGATION;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AslOutboxStatus status = AslOutboxStatus.PENDING;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(nullable = false, columnDefinition = "text")
    private String payloadJson;

    @Column(nullable = false)
    private Integer retryCount = 0;

    @Column(nullable = false)
    private Integer maxRetries = 10;

    @Column(nullable = false)
    private OffsetDateTime nextRetryAt = OffsetDateTime.now();

    @Column(length = 2000)
    private String lastError;

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    private OffsetDateTime sentAt;
}