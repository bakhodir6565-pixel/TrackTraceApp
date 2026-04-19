package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotNull;

public record PrintTestRequest(
        @NotNull Long stationId,
        String text
) {}