package com.example.tracktrace.service;

import com.example.tracktrace.config.AslProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AslScheduler {
    private final AslOutboxService outboxService;
    private final AslProperties aslProperties;

    @Scheduled(fixedDelayString = "${app.asl.scheduler-delay-ms:10000}")
    public void tick() {
        if (!aslProperties.isEnabled()) return;
        outboxService.processDueBatch();
    }
}