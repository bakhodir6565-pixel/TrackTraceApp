package com.example.tracktrace.realtime;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UiEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public UiEventPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void scan(Object payload) {
        messagingTemplate.convertAndSend("/topic/scan", new UiEvent("SCAN", payload, Instant.now()));
    }

    public void task(Object payload) {
        messagingTemplate.convertAndSend("/topic/task", new UiEvent("TASK", payload, Instant.now()));
    }

    public void alert(Object payload) {
        messagingTemplate.convertAndSend("/topic/alert", new UiEvent("ALERT", payload, Instant.now()));
    }
}