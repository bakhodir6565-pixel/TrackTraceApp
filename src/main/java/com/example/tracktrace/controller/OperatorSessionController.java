package com.example.tracktrace.controller;

import com.example.tracktrace.dto.StartSessionRequest;
import com.example.tracktrace.entity.OperatorSession;
import com.example.tracktrace.service.OperatorSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class OperatorSessionController {
    private final OperatorSessionService sessionService;

    @PostMapping("/start")
    public OperatorSession start(@Valid @RequestBody StartSessionRequest req) {
        return sessionService.start(req);
    }

    @PostMapping("/{id}/pause")
    public OperatorSession pause(@PathVariable Long id) {
        return sessionService.pause(id);
    }

    @PostMapping("/{id}/resume")
    public OperatorSession resume(@PathVariable Long id) {
        return sessionService.resume(id);
    }

    @PostMapping("/{id}/close")
    public OperatorSession close(@PathVariable Long id) {
        return sessionService.close(id);
    }

    @GetMapping("/{id}")
    public OperatorSession get(@PathVariable Long id) {
        return sessionService.get(id);
    }
}