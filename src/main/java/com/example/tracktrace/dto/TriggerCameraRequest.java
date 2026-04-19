package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record TriggerCameraRequest(
        @NotNull Long stationId,
        @NotNull @Positive Integer expectedBoxes,
        Integer maxRetries,
        Integer timeoutMs,
        List<String> fallbackCodes
) {}