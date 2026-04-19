package com.example.tracktrace.controller;

import com.example.tracktrace.dto.AslOutboxResponse;
import com.example.tracktrace.service.AslOutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asl")
@RequiredArgsConstructor
public class AslController {
    private final AslOutboxService outboxService;

    @PostMapping("/tasks/{taskId}/enqueue")
    public AslOutboxResponse enqueueTask(@PathVariable Long taskId) {
        return AslOutboxResponse.from(outboxService.enqueueAggregationForTask(taskId));
    }

    @PostMapping("/outbox/{id}/send-now")
    public AslOutboxResponse sendNow(@PathVariable Long id) {
        return AslOutboxResponse.from(outboxService.sendNow(id));
    }

    @GetMapping("/outbox")
    public List<AslOutboxResponse> outboxList() {
        return outboxService.listAll().stream().map(AslOutboxResponse::from).toList();
    }
}