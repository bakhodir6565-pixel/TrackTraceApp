package com.example.tracktrace.dto;

import jakarta.validation.constraints.NotNull;

public record StartSessionRequest(
        @NotNull Long operatorId,
        @NotNull Long stationId
) {}