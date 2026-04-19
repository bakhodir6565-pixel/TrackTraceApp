package com.example.tracktrace.controller;

import com.example.tracktrace.entity.AlertEvent;
import com.example.tracktrace.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {
    private final AlertService alertService;

    @GetMapping
    public Page<AlertEvent> list(
            @RequestParam(required = false) Boolean acknowledged,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return alertService.list(acknowledged, page, size);
    }

    @PostMapping("/{id}/ack")
    public AlertEvent acknowledge(@PathVariable Long id) {
        return alertService.acknowledge(id);
    }
}