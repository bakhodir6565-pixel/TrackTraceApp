package com.example.tracktrace.service;

import com.example.tracktrace.config.AslProperties;
import com.example.tracktrace.entity.AslOutbox;
import com.example.tracktrace.entity.Task;
import com.example.tracktrace.enums.AslOutboxStatus;
import com.example.tracktrace.enums.AslReportType;
import com.example.tracktrace.enums.TaskStatus;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.repository.AslOutboxRepository;
import com.example.tracktrace.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AslOutboxService {
    private final AslOutboxRepository outboxRepository;
    private final TaskRepository taskRepository;
    private final AslAggregationBuilderService payloadBuilder;
    private final AslHttpClientService aslHttpClientService;
    private final AlertService alertService;
    private final AslProperties aslProperties;

    @Transactional
    public AslOutbox enqueueAggregationForTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));

        if (task.getStatus() != TaskStatus.COMPLETED) {
            throw new ApiException(HttpStatus.CONFLICT, "Task must be COMPLETED before sending aggregation");
        }

        var existing = outboxRepository.findByTaskIdAndReportType(taskId, AslReportType.AGGREGATION);
        if (existing.isPresent()) return existing.get();

        String payload = payloadBuilder.buildAggregationPayload(taskId);

        AslOutbox row = new AslOutbox();
        row.setTask(task);
        row.setReportType(AslReportType.AGGREGATION);
        row.setStatus(AslOutboxStatus.PENDING);
        row.setPayloadJson(payload);
        row.setRetryCount(0);
        row.setMaxRetries(aslProperties.getMaxRetries());
        row.setNextRetryAt(OffsetDateTime.now());
        return outboxRepository.save(row);
    }

    @Transactional
    public AslOutbox sendNow(Long outboxId) {
        AslOutbox row = outboxRepository.findById(outboxId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Outbox item not found"));
        return trySend(row);
    }

    @Transactional
    public void processDueBatch() {
        List<AslOutboxStatus> statuses = List.of(AslOutboxStatus.PENDING, AslOutboxStatus.RETRY);
        List<AslOutbox> due = outboxRepository.findByStatusInAndNextRetryAtLessThanEqualOrderByIdAsc(
                statuses,
                OffsetDateTime.now(),
                PageRequest.of(0, aslProperties.getBatchSize())
        );

        for (AslOutbox row : due) {
            trySend(row);
        }
    }

    public List<AslOutbox> listAll() {
        return outboxRepository.findAll();
    }

    private AslOutbox trySend(AslOutbox row) {
        try {
            aslHttpClientService.sendAggregation(row.getPayloadJson());
            row.setStatus(AslOutboxStatus.SENT);
            row.setSentAt(OffsetDateTime.now());
            row.setLastError(null);
            return outboxRepository.save(row);
        } catch (Exception ex) {
            int retry = row.getRetryCount() + 1;
            row.setRetryCount(retry);
            row.setLastError(ex.getMessage());

            if (retry >= row.getMaxRetries()) {
                row.setStatus(AslOutboxStatus.FAILED);
                alertService.error(
                        "ASL_SEND_FAILED",
                        "ASL send permanently failed. outboxId=" + row.getId() + ", error=" + ex.getMessage(),
                        "ASL"
                );
            } else {
                row.setStatus(AslOutboxStatus.RETRY);
                long delay = computeBackoffSeconds(retry);
                row.setNextRetryAt(OffsetDateTime.now().plusSeconds(delay));
                alertService.warn(
                        "ASL_SEND_RETRY",
                        "ASL send failed; will retry. outboxId=" + row.getId() + ", retry=" + retry,
                        "ASL"
                );
            }
            return outboxRepository.save(row);
        }
    }

    private long computeBackoffSeconds(int retryCount) {
        long base = aslProperties.getRetryBaseSeconds();
        long delay = base * (1L << Math.min(retryCount - 1, 10));
        return Math.min(delay, 3600);
    }
}