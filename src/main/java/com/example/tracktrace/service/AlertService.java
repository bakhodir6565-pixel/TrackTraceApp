package com.example.tracktrace.service;

import com.example.tracktrace.entity.AlertEvent;
import com.example.tracktrace.enums.AlertLevel;
import com.example.tracktrace.exception.ApiException;
import com.example.tracktrace.realtime.UiEventPublisher;
import com.example.tracktrace.repository.AlertEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AlertService {
    private final AlertEventRepository alertRepository;
    private final UiEventPublisher uiEventPublisher;

    @Transactional
    public void info(String code, String message, String source) {
        save(AlertLevel.INFO, code, message, source);
    }

    @Transactional
    public void warn(String code, String message, String source) {
        save(AlertLevel.WARN, code, message, source);
    }

    @Transactional
    public void error(String code, String message, String source) {
        save(AlertLevel.ERROR, code, message, source);
    }

    @Transactional
    public AlertEvent acknowledge(Long id) {
        AlertEvent a = alertRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Alert not found"));
        a.setAcknowledged(true);
        a.setAcknowledgedAt(OffsetDateTime.now());
        a = alertRepository.save(a);
        uiEventPublisher.alert(Map.of("level", a.getLevel(), "message", a.getMessage()));
        return a;
    }

    public Page<AlertEvent> list(Boolean acknowledged, int page, int size) {
        PageRequest pr = PageRequest.of(page, size);
        if (acknowledged == null) {
            return alertRepository.findAllByOrderByCreatedAtDesc(pr);
        }
        return alertRepository.findByAcknowledgedOrderByCreatedAtDesc(acknowledged, pr);
    }

    private void save(AlertLevel level, String code, String message, String source) {
        AlertEvent a = new AlertEvent();
        a.setLevel(level);
        a.setCode(code);
        a.setMessage(message);
        a.setSource(source);
        a = alertRepository.save(a);
        uiEventPublisher.alert(Map.of("level", a.getLevel(), "message", a.getMessage()));
    }
}